package org.daylight.jda.functionality.loading;

import java.util.List;

import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

public class LoadingMessagesListPackager extends LoadingMessagesPackager {
	private List<MessageCreateBuilder> list;
	
	public LoadingMessagesListPackager(List<MessageCreateBuilder> list, boolean realAttachments) {
		super(null, realAttachments);
		this.list = list;
	}
	
	@Override
	protected void send(MessageCreateBuilder b) {
		list.add(b);
	}
	
	public List<MessageCreateBuilder> getMessageList() {
		return list;
	}
}
