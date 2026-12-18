package com.training.dctm.job;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class JobDefaultArguments {
	private String userName;
	private String docbaseName;
	private String authors;
	private Date autheringdate;

	public JobDefaultArguments() {
	}

	public Date getAutheringdate() { return autheringdate; }
	public void setAutheringdate(Date autheringdate) { this.autheringdate = autheringdate; }

	public String getAuthors() { return authors; }
	public void setAuthors(String authors) { this.authors = authors; }

	public String getUserName() { return userName; }
	public void setUserName(String userName) { this.userName = userName; }

	public String getDocbaseName() { return docbaseName; }
	public void setDocbaseName(String docbaseName) { this.docbaseName = docbaseName; }

	/** Authoring day as yyyy-MM-dd, for a DQL DATE() literal. */
	public String getDayStartDql() {
		return new SimpleDateFormat("dd/MM/yyyy").format(autheringdate);
	}

	/** Next day as yyyy-MM-dd, used as the exclusive upper limit. */
	public String getNextDayDql() {
		Calendar c = Calendar.getInstance();
		c.setTime(autheringdate);
		c.add(Calendar.DAY_OF_MONTH, 1);
		return new SimpleDateFormat("dd/MM/yyyy").format(c.getTime());
	}
}