package com.ot.testing.Testing.basicserver.db;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBManager {
	private static HikariDataSource DATA_SOURCE;
	static {
		HikariConfig config=new HikariConfig();
		
		config.setJdbcUrl("jdbc:postgresql://localhost:5432/FilesManager");
		config.setUsername("root");
		config.setPassword("root");
		
		config.setMaximumPoolSize(10);
		config.setMinimumIdle(2);
//		String catalog=config.getCatalog();
//		System.out.println("Connection init sql: "+config.getConnectionInitSql());
//		System.out.println("Catalog "+catalog);
//		System.out.println(""+config.getDriverClassName());
//		System.out.println(""+config.getIdleTimeout());
//		System.out.println(""+config.getJdbcUrl());
//		System.out.println(""+config.getLeakDetectionThreshold());
//		System.out.println(""+config.getPoolName());
//		System.out.println(""+config.getSchema());
//		System.out.println(""+config.getDataSourceProperties());
		DATA_SOURCE=new HikariDataSource(config);
	}
	
	private DBManager() {}
	public static Connection getConnection() throws SQLException {
		return DATA_SOURCE.getConnection();
	}
}
