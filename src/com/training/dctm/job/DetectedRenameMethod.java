
package com.training.dctm.job;

import com.documentum.fc.client.DfQuery;
import com.documentum.fc.client.IDfCollection;
import com.documentum.fc.client.IDfModule;
import com.documentum.fc.client.IDfQuery;
import com.documentum.fc.client.IDfSession;

import com.documentum.fc.common.DfLogger;
import com.documentum.fc.methodserver.IDfMethod;

import java.io.PrintWriter;

import java.util.Map;

public class DetectedRenameMethod implements IDfModule, IDfMethod {

	@Override
	public int execute(Map map, PrintWriter printWriter) throws Exception {

		DfcSessionUtil dfcSessionUtil = null;
		IDfSession dfcSession = null;
		IDfCollection collection = null;

		try {

			DfLogger.info(this, "Checking Method Execution", null, null);

			JobDefaultArguments jobDefaultArguments = parseArguments(map);

			dfcSessionUtil = new DfcSessionUtil();

			dfcSession = dfcSessionUtil.getSession(jobDefaultArguments.getUserName(), "",
					jobDefaultArguments.getDocbaseName());

			DfLogger.info(this, dfcSession.getDBMSName(), null, null);

			DfLogger.info(this, "Executing DQL Query", null, null);

			String dql = "select *\n" + "from training_document\n" + "where  any (td_authors = '"
					+ jobDefaultArguments.getAuthors() + "' and td_authoring_date = DATE('"
					+ jobDefaultArguments.getAutheringdate() + "','dd/mm/yyyy hh:mi:ss') and i_position = -4)";

			IDfQuery query = new DfQuery();

			query.setDQL(dql);

			collection = query.execute(dfcSession, IDfQuery.DF_READ_QUERY);

			// Collect audit trail records

			while (collection.next()) {

				collection.setString("object_name", "Detectednew");

			}

		} catch (Exception e) {

			DfLogger.error(this, "Exception occurred: {0}", new String[] { e.getMessage() }, e);

			throw new Exception(e);

		} finally {

			if (collection != null) {
				try {
					collection.close();
				} catch (Exception e) {
					DfLogger.error(this, "Error closing collection: {0}", new String[] { e.getMessage() }, e);
				}
			}

			if (dfcSession != null) {
				dfcSessionUtil.releaseSession(dfcSession);
			}
		}

		return 0;
	}

	public JobDefaultArguments parseArguments(Map<Object, Object> map) {

		JobDefaultArguments jobDefaultArguments = new JobDefaultArguments();

		for (Map.Entry<Object, Object> entryObj : map.entrySet()) {

			String key = (String) entryObj.getKey();

			String[] value = (String[]) entryObj.getValue();

			DfLogger.info(this, "Key: " + key, null, null);

			if (key.equals("user_name")) {
				jobDefaultArguments.setUserName(value[0]);
			}

			if (key.equals("docbase_name")) {
				jobDefaultArguments.setDocbaseName(value[0]);
			}

			if (key.equals("td_authoring_date")) {
				jobDefaultArguments.setAutheringdate(value[0]);
			}
			if (key.equals("td_authors")) {
				jobDefaultArguments.setAuthors(value[0]);
			}

		}

		return jobDefaultArguments;
	}

}
