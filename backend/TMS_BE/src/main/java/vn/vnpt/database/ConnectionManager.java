package vn.vnpt.database;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.orm.jpa.EntityManagerFactoryInfo;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Component
public class ConnectionManager {

	// A.6.16 - Đa nguồn dữ liệu: DEFAULT (nghiệp vụ), HRM, FINANCE (báo cáo đọc DB khác)
	public enum Connections {
		DEFAULT, HRM, FINANCE
	}

	private static Map<String, HikariDataSource> mapHikariDataSources = new HashMap<String, HikariDataSource>();

	public ConnectionManager(ConnectionConfiguration connectionConfiguration, EntityManager entityManager)
			throws SQLException {
		// this.entityManager = entityManager;
		if (entityManager != null) {
			try {
				EntityManagerFactoryInfo info = ((EntityManagerFactoryInfo) entityManager.getEntityManagerFactory());
				mapHikariDataSources.put(Connections.DEFAULT.name().toLowerCase(),
						(HikariDataSource) info.getDataSource());
			} catch (Exception e) {
			}
		}
	}

	public DataSource getDataSource() {
		return getDataSource(Connections.DEFAULT);
	}

	public DataSource getDataSource(Connections connection) {
		return getDataSource(connection.name().toLowerCase());
	}

	private DataSource getDataSource(String name) {
		name = Connections.DEFAULT.name().toLowerCase();
		return mapHikariDataSources.get(name);
	}
}
