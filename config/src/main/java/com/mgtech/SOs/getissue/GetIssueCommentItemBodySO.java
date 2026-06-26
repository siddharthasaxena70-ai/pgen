package com.mgtech.SOs.getissue;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GetIssueCommentItemBodySO {

	@JsonProperty("type")
	private String type;

	@JsonProperty("version")
	private int version;

	@JsonProperty("content")
	private List<GetIssueCustomItems> contentList;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public List<GetIssueCustomItems> getContentList() {
		return contentList;
	}

	public void setContentList(List<GetIssueCustomItems> contentList) {
		this.contentList = contentList;
	}

	/*
	 * public static class Body { private String type; private int version; private
	 * Content[] content;
	 * 
	 * public String getType() { return type; }
	 * 
	 * public void setType(String type) { this.type = type; }
	 * 
	 * public int getVersion() { return version; }
	 * 
	 * public void setVersion(int version) { this.version = version; }
	 * 
	 * public Content[] getContent() { return content; }
	 * 
	 * public void setContent(Content[] content) { this.content = content; } }
	 * 
	 * public static class Content { private String type; private ParagraphContent[]
	 * content; private MediaSingle mediaSingle;
	 * 
	 * public String getType() { return type; }
	 * 
	 * public void setType(String type) { this.type = type; }
	 * 
	 * public ParagraphContent[] getContent() { return content; }
	 * 
	 * public void setContent(ParagraphContent[] content) { this.content = content;
	 * }
	 * 
	 * public MediaSingle getMediaSingle() { return mediaSingle; }
	 * 
	 * public void setMediaSingle(MediaSingle mediaSingle) { this.mediaSingle =
	 * mediaSingle; } }
	 * 
	 * public static class ParagraphContent { private String type; private String
	 * text;
	 * 
	 * public String getType() { return type; }
	 * 
	 * public void setType(String type) { this.type = type; }
	 * 
	 * public String getText() { return text; }
	 * 
	 * public void setText(String text) { this.text = text; } }
	 * 
	 * public static class MediaSingle { private Media[] content; private Attrs
	 * attrs;
	 * 
	 * public Media[] getContent() { return content; }
	 * 
	 * public void setContent(Media[] content) { this.content = content; }
	 * 
	 * public Attrs getAttrs() { return attrs; }
	 * 
	 * public void setAttrs(Attrs attrs) { this.attrs = attrs; } }
	 * 
	 * public static class Media { private String type; private String id; private
	 * String collection; private int width; private int height; private String alt;
	 * 
	 * public String getType() { return type; }
	 * 
	 * public void setType(String type) { this.type = type; }
	 * 
	 * public String getId() { return id; }
	 * 
	 * public void setId(String id) { this.id = id; }
	 * 
	 * public String getCollection() { return collection; }
	 * 
	 * public void setCollection(String collection) { this.collection = collection;
	 * }
	 * 
	 * public int getWidth() { return width; }
	 * 
	 * public void setWidth(int width) { this.width = width; }
	 * 
	 * public int getHeight() { return height; }
	 * 
	 * public void setHeight(int height) { this.height = height; }
	 * 
	 * public String getAlt() { return alt; }
	 * 
	 * public void setAlt(String alt) { this.alt = alt; } }
	 * 
	 * public static class Attrs { private String layout;
	 * 
	 * public String getLayout() { return layout; }
	 * 
	 * public void setLayout(String layout) { this.layout = layout; } }
	 */

}
