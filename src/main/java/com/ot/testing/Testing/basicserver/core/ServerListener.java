package com.ot.testing.Testing.basicserver.core;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.config.Configuration;

public class ServerListener {
	private static final Logger LOG = LoggerFactory.getLogger(ServerListener.class);

	private int workerThreads;
	private int port;
	private String host;
	private long socketTimeout;
	private Path webRoot;
	private Thread acceptorThread;
	private ThreadPoolExecutor workerPool;
	private ServerSocket serverSocket;
	private volatile boolean running;

	public ServerListener(Configuration configurations) {
		workerThreads = configurations.getThreads();
		port = configurations.getPort();
		host = configurations.getHost();
		socketTimeout = configurations.getSocketTimeout();
		webRoot = configurations.getWebRoot();
	}

	public void start() {
		try {
			serverSocket = new ServerSocket(port, 50, InetAddress.getByName(host));
			running = true;

			AtomicInteger counter = new AtomicInteger();

			ThreadFactory factory = r -> {
				Thread thread = new Thread(r);
				thread.setName("http-worker-" + counter.incrementAndGet());

				return thread;
			};

			LOG.info("Server bound successfully on {}:{}", host, port);
			workerPool = new ThreadPoolExecutor(workerThreads, workerThreads, 0L, TimeUnit.MILLISECONDS,
					new ArrayBlockingQueue<>(100), factory, new ThreadPoolExecutor.AbortPolicy());

			LOG.info("Worker pool initialized with {} threads", workerThreads);

			acceptorThread = new Thread(() -> {
				LOG.info("Acceptor thread started: {}", Thread.currentThread().getName());

				while (running && !serverSocket.isClosed()) {
					LOG.debug("Waiting for incoming client connection");
					try {
						Socket socket = serverSocket.accept();
						LOG.info("Start - User request received.");
						LOG.info("Client connected from {}:{}", socket.getInetAddress().getHostAddress(),
								socket.getPort());

						int timeout = (int) Duration.ofSeconds(socketTimeout).toMillis();
						socket.setSoTimeout(timeout);

						LOG.debug("Socket read timeout configured: {} ms", timeout);
						LOG.debug("Pool Stats -> Active: {}, Queue: {}, Completed: {}", workerPool.getActiveCount(),
								workerPool.getQueue().size(), workerPool.getCompletedTaskCount());
						try {

							LOG.debug("Submitting client to worker pool");
							workerPool.submit(new HttpConnectionWorker(socket, webRoot));

						} catch (RejectedExecutionException e) {
							if (running)
								LOG.error("Failed while accepting client connection", e);

							LOG.warn(
									"Request rejected. Worker pool exhausted. "
											+ "Active Threads: {}, Queue Size: {}, Client: {}:{}",
									workerPool.getActiveCount(), workerPool.getQueue().size(),
									socket.getInetAddress().getHostAddress(), socket.getPort());
							try {
								socket.close();
							} catch (IOException e1) {
								LOG.error("Failed to close the socket: {}", e);
							}
						}
					} catch (IOException e) {
						LOG.error("Error while accepting request: {}", e);
					}
				}
				LOG.info("Acceptor thread terminated");
			}, "server-acceptor");

			acceptorThread.setDaemon(false);
			acceptorThread.start();
			LOG.info("Server startup completed");

		} catch (Exception e) {
			LOG.error("Server error", e);
		}
	}

	public void stop() throws IOException {
		LOG.info("Shutdown request received");
		running = false;
		if (serverSocket != null && !serverSocket.isClosed()) {
			LOG.info("Closing server socket");
			serverSocket.close();
		}
		if (workerPool != null) {
			LOG.info("Shutting down worker pool");
			workerPool.shutdown();
		}
		LOG.info("Server shutdown completed");
	}
}
