package com.ot.testing.Testing.dsa;

import java.util.ArrayList;
import java.util.List;

public class QueueTest<A> {

	Node<A> front;
	Node<A> rear;
	long size;

	public QueueTest() {
		front = rear = null;
		size = 0;
	}

	class Node<A> {
		Node<A> next;
		A value;

		public Node(A value) {
			this.value = value;
		}

		public Node<A> getNext() {
			return next;
		}

		public void setNext(Node<A> next) {
			this.next = next;
		}

		public A getValue() {
			return value;
		}

		public void setValue(A value) {
			this.value = value;
		}

	}

	public void offer(A value) {
		Node<A> node = new Node<>(value);
		if (rear == null) {
			front = rear = node;
		} else {
			rear.next = node;
			rear = node;
		}
		size++;
	}

	public A poll() {
		if (rear == null)
			throw new RuntimeException("No elements exist for polling from the queue");
		Node<A> node = front;
		front = front.next;
		if (front == null)
			rear = null;
		size--;
		return node.value;
	}

	public long size() {
		return size;
	}

	public A peek() {
		return front.value;
	}

	public boolean isEmpty() {
		return size == 0;
	}

	public List<A> traverse() {
		List<A> list = new ArrayList<>();

		Node<A> temp = front;
		while (temp != null) {
			list.add(temp.value);
			temp = temp.next;
		}

		return list;
	}

}
