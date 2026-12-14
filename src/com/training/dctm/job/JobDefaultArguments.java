package com.training.dctm.job;

public class JobDefaultArguments {
	private String userName;
	private String docbaseName;
	private String authors;
	private String autheringdate;

	public String getAutheringdate() {
		return autheringdate;
	}

	public void setAutheringdate(String autheringdate) {
		this.autheringdate = autheringdate;
	}

	public String getAuthors() {
		return authors;
	}

	public void setAuthors(String authors) {
		this.authors = authors;
	}

	public JobDefaultArguments() {
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getDocbaseName() {
		return docbaseName;
	}

	public void setDocbaseName(String docbaseName) {
		this.docbaseName = docbaseName;
	}

}
