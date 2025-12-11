package com.unravel.repository;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
@Slf4j
public class HikariPoolMonitor {

	private final HikariDataSource hikariDataSource;

	public HikariPoolMonitor(DataSource dataSource) {
		if (!(dataSource instanceof HikariDataSource)) {
			throw new IllegalStateException("DataSource is not HikariDataSource");
		}
		this.hikariDataSource = (HikariDataSource) dataSource;
	}

	@Scheduled(initialDelay = 10000, fixedDelay = 5000)
	public void logPoolStats() {
		HikariPoolMXBean poolBean = hikariDataSource.getHikariPoolMXBean();
		if (poolBean == null) {
			log.debug("HikariCP pool MXBean not available or pool not initialized yet");
			return;
		}
		int active = poolBean.getActiveConnections();
		int idle = poolBean.getIdleConnections();
		int total = poolBean.getTotalConnections();
		int pending = poolBean.getThreadsAwaitingConnection();

		log.info("HikariCP - active: {}, idle: {}, total: {}, waiting: {}",
				active, idle, total, pending);
	}
}
