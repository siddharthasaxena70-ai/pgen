package com.mgtech.SOs.createissue;

import java.util.List;

public class CreateIssueDescription {
	private String type;
	private Long version;
	private List<CreateIssueContent> content;

	public static class CreateIssueContent {
		private String type;
		private List<CreateIssueContentItem> content;

		public static class CreateIssueContentItem {
			private String text;
			private String type;

			public String getText() {
				return text;
			}

			public void setText(String text) {
				this.text = text;
			}

			public String getType() {
				return type;
			}

			public void setType(String type) {
				this.type = type;
			}

			@Override
			public String toString() {
				return "CreateIssueContentItem [text=" + text + ", type=" + type + "]";
			}
		}

		public List<CreateIssueContentItem> getContent() {
			return content;
		}

		public void setContent(List<CreateIssueContentItem> content) {
			this.content = content;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		@Override
		public String toString() {
			return "CreateIssueContent [type=" + type + ", content=" + content + "]";
		}

	}

	public List<CreateIssueContent> getContent() {
		return content;
	}

	public void setContent(List<CreateIssueContent> content) {
		this.content = content;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}

	@Override
	public String toString() {
		return "CreateIssueDescription [type=" + type + ", version=" + version + ", content=" + content + "]";
	}

}