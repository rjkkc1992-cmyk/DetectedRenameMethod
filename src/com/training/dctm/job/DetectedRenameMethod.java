package com.training.dctm.job;

import com.documentum.fc.client.DfQuery;
import com.documentum.fc.client.IDfCollection;
import com.documentum.fc.client.IDfModule;
import com.documentum.fc.client.IDfQuery;
import com.documentum.fc.client.IDfSession;
import com.documentum.fc.client.IDfSysObject;
import com.documentum.fc.common.DfId;
import com.documentum.fc.common.DfLogger;
import com.documentum.fc.methodserver.IDfMethod;

import java.io.PrintWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class DetectedRenameMethod implements IDfModule, IDfMethod {

	private static final String NEW_NAME = "Test1Detected.pdf";

	@Override
	public int execute(Map map, PrintWriter printWriter) throws Exception {

		DfcSessionUtil dfcSessionUtil = null;
		IDfSession dfcSession = null;
		IDfCollection collection = null;

		try {
			DfLogger.info(this, "Checking Method Execution", null, null);

			JobDefaultArguments args = parseArguments(map);

			dfcSessionUtil = new DfcSessionUtil();
			dfcSession = dfcSessionUtil.getSession(args.getUserName(), "", args.getDocbaseName());

			String author = args.getAuthors().replace("'", "''");

			String dql = "select r_object_id from training_document"
					+ " where any (td_authors = '" + author + "'"
					+ " and td_authoring_date >= DATE('" + args.getDayStartDql() + "','dd/mm/yyyy')"
					+ " and td_authoring_date <  DATE('" + args.getNextDayDql() + "','dd/mm/yyyy')"
					+ " and i_position = -4)";

			DfLogger.info(this, "Executing query: {0}", new String[] { dql }, null);

			IDfQuery query = new DfQuery();
			query.setDQL(dql);
			collection = query.execute(dfcSession, IDfQuery.DF_READ_QUERY);

			// collect the ids first, then close the collection before updating
			List<String> ids = new ArrayList<String>();
			while (collection.next()) {
				ids.add(collection.getString("r_object_id"));
			}
			collection.close();
			collection = null;

			int renamed = 0;
			for (String id : ids) {
				IDfSysObject obj = (IDfSysObject) dfcSession.getObject(new DfId(id));
				obj.setObjectName(NEW_NAME);
				obj.save();
				renamed++;
			}
			DfLogger.info(this, "Matched {0}, renamed {1}",
					new String[] { String.valueOf(ids.size()), String.valueOf(renamed) }, null);

			// success path: release the session here
			dfcSessionUtil.releaseSession(dfcSession);
			dfcSession = null;

		} catch (Exception e) {
			DfLogger.error(this, "Exception occurred: {0}", new String[] { e.getMessage() }, e);

			// failure path: clean up before rethrowing
			closeCollectionQuietly(collection);
			releaseSessionQuietly(dfcSessionUtil, dfcSession);

			throw new Exception(e);
		}
		return 0;
	}

	private void closeCollectionQuietly(IDfCollection collection) {
		if (collection != null) {
			try {
				collection.close();
			} catch (Exception ex) {
				DfLogger.error(this, "Error closing collection: {0}", new String[] { ex.getMessage() }, ex);
			}
		}
	}

	private void releaseSessionQuietly(DfcSessionUtil util, IDfSession session) {
		if (util != null && session != null) {
			try {
				util.releaseSession(session);
			} catch (Exception ex) {
				DfLogger.error(this, "Error releasing session: {0}", new String[] { ex.getMessage() }, ex);
			}
		}
	}

	public JobDefaultArguments parseArguments(Map<Object, Object> map) {

		JobDefaultArguments a = new JobDefaultArguments();

		for (Map.Entry<Object, Object> e : map.entrySet()) {
			String key = (String) e.getKey();
			Object raw = e.getValue();
			if (!(raw instanceof String[]) || ((String[]) raw).length == 0) {
				continue;
			}
			String value = ((String[]) raw)[0];
			DfLogger.info(this, "Key: {0}, Value: {1}", new String[] { key, value }, null);

			if (key.equals("user_name"))         a.setUserName(value);
			if (key.equals("docbase_name"))      a.setDocbaseName(value);
			if (key.equals("td_authors"))        a.setAuthors(value);
			if (key.equals("td_authoring_date")) a.setAutheringdate(parseDate(value));
		}
		return a;
	}

	/** Accepts dd/MM/yyyy only; rejects impossible dates such as 31/11/2026. */
	private Date parseDate(String text) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			sdf.setLenient(false);
			return sdf.parse(text.trim());
		} catch (ParseException ex) {
			throw new IllegalArgumentException(
					"td_authoring_date '" + text + "' is invalid. Use dd/MM/yyyy, e.g. 15/11/2026");
		}
	}
}