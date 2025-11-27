package org.daylight.jda.stickers.slash;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import net.dv8tion.jda.api.exceptions.ContextException;
import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.data.SavingProcess;
import org.daylight.jda.functionality.ChannelsManager;
import org.daylight.jda.functionality.MessageBuffer;
import org.daylight.jda.functionality.loading.types.ChannelLoading;
import org.daylight.jda.functionality.loading.types.MemberRolesLoading;
import org.daylight.jda.functionality.loading.types.RoleLoading;
import org.daylight.jda.functionality.saving.GuildInfoSaving;
import org.daylight.jda.utils.ExceptionHandling;
import org.daylight.jda.utils.JdaUtils;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.JDA.Status;
import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.exceptions.InteractionExpiredException;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import net.dv8tion.jda.api.utils.messages.MessageEditData;

public class SlashCommandsListener extends ListenerAdapter {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	private boolean allowToOthers = true;
	public static final String mainImagesPath = "D:\\Stuff\\Development\\JDA\\StickerImages\\";
	
	public static void defer(SlashCommandInteractionEvent e) {
		e.deferReply().queue();
	}
	
	public static void defer(SlashCommandInteractionEvent e, boolean ephemeral) {
		e.deferReply(ephemeral).queue();
	}
	
	public static void replyToDeferred(SlashCommandInteractionEvent e, String text) {
		try {
			if(!e.isAcknowledged()) e.reply(text).queue();
			else e.getInteraction().getHook().editOriginal(text).queue();
        } catch (InteractionExpiredException e1) {
			e.getChannel().sendMessage(text).queue();
        }
	}
	
	public static void replyToDeferred(SlashCommandInteractionEvent e, String text, HashSet<MentionType> allowedMentions) {
		try {
			if(!e.isAcknowledged()) e.reply(text).setAllowedMentions(allowedMentions).queue();
			else e.getInteraction().getHook().editOriginal(text).setAllowedMentions(allowedMentions).queue();
		} catch (InteractionExpiredException e1) {
			e.getChannel().sendMessage(text).queue();
		}
	}
	
	public static void replyToDeferred(SlashCommandInteractionEvent e, MessageEditData data) {
		try {
			if(!e.isAcknowledged()) e.reply(MessageCreateData.fromEditData(data)).queue();
			else e.getInteraction().getHook().editOriginal(data).queue();
		} catch (InteractionExpiredException e1) {
			e.getChannel().sendMessage(MessageCreateData.fromEditData(data)).queue();
		}
	}
	
	@Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent e) {
		if(JdaSavesMain.jda.getStatus() != Status.CONNECTED) return;
		if(e.getUser().isBot()) return;
		References.executorService.submit(() -> {
			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
			if(e.getUser().getIdLong() == JdaSavesMain.daylightId || e.getUser().getIdLong() == JdaSavesMain.moonlightId) {
				if(e.isFromGuild()) {
					if (e.getName().equals("load_roles")) {
			        	String saveId = e.getOption("saveid").getAsString();
			        	String guildFromId = e.getOption("guildfromid").getAsString();
			        	boolean dontCreate = false;
			        	if(e.getOption("dontcreate") != null) dontCreate = e.getOption("dontcreate").getAsBoolean();
			        	defer(e);
			        	RoleLoading.getInstance().sortRoles(saveId, guildFromId, e.getGuild().getId(), !dontCreate);
			        	replyToDeferred(e, "Успешно загружены все роли");
			        }
					else if (e.getName().equals("load_channels")) {
			        	String saveId = e.getOption("saveid").getAsString();
			        	String guildFromId = e.getOption("guildfromid").getAsString();
			        	boolean dontCreate = false;
			        	if(e.getOption("dontcreate") != null) dontCreate = e.getOption("dontcreate").getAsBoolean();
			        	defer(e);
			        	ChannelLoading.getInstance().loadItems(saveId, guildFromId, e.getGuild().getId(), !dontCreate);
			        	replyToDeferred(e, "Успешно загружены все каналы");
			        }
					else if (e.getName().equals("load_member_roles")) {
			        	String saveId = e.getOption("saveid").getAsString();
			        	String guildFromId = e.getOption("guildfromid").getAsString();
			        	defer(e);
			        	MemberRolesLoading.getInstance().loadItems(saveId, guildFromId, e.getGuild().getId(), false);
			        	replyToDeferred(e, "Успешно загружены все роли участников");
			        }
					else if (e.getName().equals("save_full")) {
						try {
				        	String saveId = e.getOption("saveid").getAsString();
				        	defer(e);

                            MessageBuffer replyTo = new MessageBuffer(e.getGuildChannel().asTextChannel(), 5);
				        	SavingProcess sp = SavingProcess.newSavingProcess(e.getMember().getIdLong());
				        	replyToDeferred(e, "Выполняется сохранение, ID процесса: " + sp.getId());
				        	
							GuildInfoSaving.saveServerGeneralData(e.getGuild(), saveId, true);
			        		log.info("Основные данные сервера успешно сохранены. Начинается сохранение сообщений...");
                            replyTo.sendMessage("Основные данные сервера успешно сохранены. Начинается сохранение сообщений...");
			        		ChannelsManager.save(e.getGuild(), saveId, replyTo, sp, true);
                            replyTo.sendMessage("Сервер успешно сохранён.");
                            replyTo.shutdown();
						} catch (Throwable e1) {
							References.currentlySaving = false;
							throw e1;
						}
			        }
					else if (e.getName().equals("save_general")) {
			        	String saveId = e.getOption("saveid").getAsString();
			        	boolean skipSomeThreads = false;
			        	if(e.getOption("skipsomethreads") != null) skipSomeThreads = e.getOption("skipsomethreads").getAsBoolean();
			        	defer(e);
			        	
			        	SavingProcess sp = SavingProcess.newSavingProcess(e.getMember().getIdLong());
			        	replyToDeferred(e, "Выполняется сохранение основных данных, ID процесса: " + sp.getId());
						GuildInfoSaving.saveServerGeneralData(e.getGuild(), saveId, !skipSomeThreads);
		        		log.info("Основные данные сервера успешно сохранены");
		        		replyToDeferred(e, "Все основные данные сервера успешно сохранены.");
			        }
					else if(e.getName().equals("stop_process")) {
	        			SavingProcess sp = References.findProcess((int) Math.floor(e.getOption("processid").getAsDouble())); // .getAsLong()
	        			if(sp==null) e.getChannel().sendMessage("Такого процесса не существует!").queue();
	        			else {
	        				sp.setShouldBeRunning(false);
	        			}
		        	}
				}
			}
//		} catch (ContextException e1) {
//			System.out.println("A ContextException");
//			e1.printStackTrace();
//			System.out.println(e.getInteraction() + " " + e.getChannel());
//			if(e.getInteraction()!=null) System.out.println(e.getInteraction().getCommandString());
//			if(e.getChannel()!=null) {
//				System.out.println(e.getChannel().getName());
//				try { e.getChannel().sendMessage("ContextException, причина не установлена").queue(); } catch (Throwable e2) { System.out.println("Couldn't send a message about a ContextException"); }
//			}
//		} catch (Throwable e1) {
//    		try {
//    			System.out.println("An exception in SlashCommandsListener Interaction, recieved slash command name: " + e.getName() + ", exception: ");
//    			e1.printStackTrace();
//    			e.reply("Произошла ошибка при выполнении слеш-комманды:").queue();
//    			JdaUtils.sendPossiblyMultipleMessages(e.getChannel(), ExceptionHandling.cutOffStacktraceEndingForChat(e1));
//    		} catch (Throwable e2) {
//    			System.out.println("Exception in alerting about an exception:");
//    			e2.printStackTrace();
//    		}
//		}
			}, () -> {
				System.out.println("An exception in SlashCommandsListener Interaction, recieved slash command name: " + e.getName());
    		}, "Произошла ошибка при выполнении слеш-комманды:");
		});
    }
	
	@Override
    public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent e) {
		if(JdaSavesMain.jda.getStatus() != Status.CONNECTED) return;
		try {
			if(!allowToOthers && e.getUser().getIdLong()!=JdaSavesMain.daylightId) return;
	        if ((e.getName().equals("load_roles") || e.getName().equals("load_channels") || e.getName().equals("load_member_roles") || e.getName().equals("save_full") || e.getName().equals("save_general")) && e.getFocusedOption().getName().equals("saveid")) {
//	        	System.out.println(References.getAvaliableSaveIds());
	        	JdaUtils.applyFilteredinteractionSuggestions(e, References.getAvaliableSaveIds());
	        }
	        else if ((e.getName().equals("load_roles") || e.getName().equals("load_channels") || e.getName().equals("load_member_roles")) && e.getFocusedOption().getName().equals("guildfromid") && e.getOption("saveid") != null) {
	        	JdaUtils.applyFilteredinteractionSuggestions(e, References.getAvaliableGuildsInSave(e.getOption("saveid").getAsString()));
	        }
	        else if (e.getName().equals("stop_process") && e.getOption("processid") != null) {
	        	JdaUtils.applyFilteredinteractionSuggestions(e, References.findProcessIdsForUser(e.getMember().getIdLong()));
	        }
	        else JdaUtils.applyFilteredinteractionSuggestions(e, new ArrayList<String>());
		} catch (Throwable e1) {
    		try {
    			System.out.println("An exception in SlashCommandsListener AutoCompleteInteraction, recieved slash command name: " + e.getName() + ", exception: ");
				e1.printStackTrace();
    		} catch (Throwable e2) {
    			System.out.println("Exception in alerting about an exception:");
    			e2.printStackTrace();
    		}
		}
    }
}