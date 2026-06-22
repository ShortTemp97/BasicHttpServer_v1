package com.ot.testing.Testing.basicserver.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.pojo.FileMetadata;
import com.ot.testing.Testing.basicserver.dto.FileMetadataDTO;

public class DocsDB {
	private static final Logger LOG = LoggerFactory.getLogger(DocsDB.class);

	private static final String UPLOAD_TABLE = "uploaded_files";

	private static final String INSERT_DOCUMENT = "INSERT INTO " + UPLOAD_TABLE
			+ " (name, location, contentType, fileSize, hash, created, docUUID) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

	private static final String UPDATE_DOCUMENT_LAST_MODIFIED = "UPDATE " + UPLOAD_TABLE
			+ " SET lastModified=? WHERE docId=?";

	private static final String FETCH_RECORD = "SELECT * FROM " + UPLOAD_TABLE + " WHERE docId=?";

	private static final String UPDATE_DOCUMENT = "UPDATE " + UPLOAD_TABLE
			+ " SET location=?, contentType=?, fileSize=?, hash=?, lastModified=? WHERE docId=?";

	private static final String DELETE_DOCUMENT = "DELETE FROM " + UPLOAD_TABLE + " WHERE docId=?";

	private static final String FETCH_DOCID_BY_UUID = "SELECT docId FROM " + UPLOAD_TABLE + " WHERE docUUID=?";

	private static final String IS_DUPLICATE_DOC = "SELECT docId, name, location, contentType, fileSize, created FROM "
			+ UPLOAD_TABLE + " WHERE hash=?";

//	public static void dbConnect() {
//		try {
//			String fileName = "abc";
//			String contentType = "text/plain";
//			byte[] bodyBytes = "HelloWorld this is only for my db testing".getBytes();
//
//			Connection conn = DBManager.getConnection();
//			UUID id = UUID.randomUUID();
//			PreparedStatement ps = conn.prepareStatement("""
//					INSERT INTO uploaded_files
//					(
//					    id,
//					    file_name,
//					    content_type,
//					    file_size,
//					    upload_time,
//					    location
//					)
//					VALUES (?, ?, ?, ?, ?, ?)
//					""");
//
//			ps.setObject(1, id);
//			ps.setString(2, fileName);
//			ps.setString(3, contentType);
//			ps.setLong(4, bodyBytes.length);
//			ps.setTimestamp(5, Timestamp.from(Instant.now()));
//			ps.setString(6, "/abc/temp");
//
//			ps.executeUpdate();
//
//		} catch (SQLException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}

	public static String insertDocMeta(FileMetadata meta) throws SQLException {
		LOG.info("Persisting metadata for document name={} uuid={}", meta.name(), meta.docUUID());
		try (Connection con = DBManager.getConnection()) {
			LOG.debug("Executing INSERT_DOCUMENT query");
			PreparedStatement stmt = con.prepareStatement(INSERT_DOCUMENT);
			stmt.setString(1, meta.name());
			stmt.setString(2, meta.location());
			stmt.setString(3, meta.contentType());
			stmt.setLong(4, meta.fileSize());
			stmt.setString(5, meta.hash());
			Timestamp time = Timestamp.from(Instant.now());
			stmt.setTimestamp(6, time);
			stmt.setString(7, meta.docUUID());

			LOG.debug("Metadata: location={}, contentType={}, size={}", meta.location(), meta.contentType(),
					meta.fileSize());
			int rows = stmt.executeUpdate();
			LOG.debug("INSERT_DOCUMENT affectedRows={}", rows);
			if (rows > 0) {
				LOG.info("Row inserted successfully");
				int indexOfUUID = meta.name().indexOf("upload-");
				LOG.info("Document metadata persisted successfully uuid={}", meta.docUUID());
				return meta.name().substring(indexOfUUID);
			}
		}

		return null;
	}

	public static boolean updateLastModified(long id) throws SQLException {
		LOG.debug("Updating lastModified for docId={}", id);
		try (Connection con = DBManager.getConnection()) {
			PreparedStatement stmt = con.prepareStatement(UPDATE_DOCUMENT_LAST_MODIFIED);
			stmt.setTimestamp(1, Timestamp.from(Instant.now()));
			stmt.setLong(2, id);

			int status = stmt.executeUpdate();
			LOG.debug("UPDATE_DOCUMENT_LAST_MODIFIED affectedRows={}", status);
			if (status > 0) {
				LOG.info("Updated lastModified for docId={}", id);
				return true;
			}
		}
		LOG.warn("No document found for docId={} while updating lastModified", id);
		return false;
	}

	public static FileMetadata fetchRecord(long id) throws SQLException {
		LOG.debug("Fetching metadata for docId={}", id);
		try (Connection con = DBManager.getConnection()) {
			PreparedStatement stmt = con.prepareStatement(FETCH_RECORD);
			stmt.setLong(1, id);
			ResultSet rs = stmt.executeQuery();
			if (!rs.next()) {
				LOG.warn("Document metadata not found for docId={}", id);
				return null;
			}
			LOG.debug("Metadata fetched successfully for docId={}", id);
			return new FileMetadata(rs.getLong("docid"), rs.getString("docuuid"), rs.getString("name"),
					rs.getString("location"), rs.getString("contenttype"), rs.getString("hash"), rs.getLong("filesize"),
					rs.getTimestamp("created"), rs.getTimestamp("lastmodified"));
		}
	}

	public static int updateFile(long id, FileMetadata meta) throws SQLException {
		LOG.info("Updating metadata for docId={}", id);
		try (Connection con = DBManager.getConnection()) {
			LOG.debug("New metadata: name={}, size={}, contentType={}", meta.name(), meta.fileSize(),
					meta.contentType());
			PreparedStatement stmt = con.prepareStatement(UPDATE_DOCUMENT);

			stmt.setString(1, meta.location());
			stmt.setString(2, meta.contentType());
			stmt.setLong(3, meta.fileSize());
			stmt.setString(4, meta.hash());
			stmt.setTimestamp(5, Timestamp.from(Instant.now()));
			stmt.setLong(6, id);

			int status = stmt.executeUpdate();
			if (status > 0) {
				LOG.debug("Metadata updated successfully docId={}", id);
			} else {
				LOG.warn("Metadata update failed because docId={} does not exist", id);
			}
			return status;
		}
	}

	public static boolean deleteDocument(long id) throws SQLException {
		LOG.info("Deleting metadata docId={}", id);
		try (Connection con = DBManager.getConnection()) {
			PreparedStatement stmt = con.prepareStatement(DELETE_DOCUMENT);
			stmt.setLong(1, id);

			int status = stmt.executeUpdate();
			LOG.debug("DELETE_DOCUMENT affectedRows={}", status);

			if (status > 0) {
				LOG.info("Document metadata deleted docId={}", id);
				return true;
			}
		}
		LOG.warn("Delete requested for non-existent docId={}", id);
		return false;
	}

	public static long fetchDocId(String uuid) throws SQLException {
		LOG.debug("Fetching docId for uuid={}", uuid);
		try (Connection con = DBManager.getConnection()) {
			PreparedStatement stmt = con.prepareStatement(FETCH_DOCID_BY_UUID);
			stmt.setString(1, uuid);

			ResultSet rs = stmt.executeQuery();
			if (!rs.next()) {
				LOG.warn("No document found for uuid={}", uuid);
				return -1;
			}
			long docId = rs.getLong("docId");
			LOG.debug("Resolved docId={} for uuid: {}", docId, uuid);
			return docId;
		}
	}

	public static List<FileMetadataDTO> isDuplicateDoc(String hash) throws SQLException {
		List<FileMetadataDTO> metadata = new ArrayList<>();
		try (Connection con = DBManager.getConnection()) {
			PreparedStatement stmt = con.prepareStatement(IS_DUPLICATE_DOC);
			stmt.setString(1, hash);

			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {

				metadata.add(new FileMetadataDTO(rs.getLong("docId"), rs.getString("name"), rs.getString("contentType"),
						rs.getString("location"), rs.getLong("fileSize"), rs.getTimestamp("created")));
			}

			return metadata.isEmpty() ? null : metadata;
		}
	}
}
