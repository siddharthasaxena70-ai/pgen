package com.mgtech.SOs.getissue;

import java.util.List;

public class GetIssueDescription {
	private String type;
	private Long version;
	private List<GetIssueContent> content;

	public static class GetIssueContent {
		private String type;
		private List<ContentItem> content;

		public static class ContentItem {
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
		}

		public List<ContentItem> getContent() {
			return content;
		}

		public void setContent(List<ContentItem> content) {
			this.content = content;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

	}

	public List<GetIssueContent> getContent() {
		return content;
	}

	public void setContent(List<GetIssueContent> content) {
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
		return "GetIssueDescription [type=" + type + ", version=" + version + ", content=" + content + "]";
	}

}