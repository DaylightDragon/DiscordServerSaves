package org.daylight.jda.listeners;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.data.SavingProcess;
import org.daylight.jda.functionality.ChannelsManager;
import org.daylight.jda.functionality.MessageBuffer;
import org.daylight.jda.functionality.loading.LoadingMessages;
import org.daylight.jda.functionality.loading.types.ChannelLoading;
import org.daylight.jda.functionality.loading.types.EmojiLoading;
import org.daylight.jda.functionality.loading.types.MemberRolesLoading;
import org.daylight.jda.functionality.loading.types.RoleLoading;
import org.daylight.jda.functionality.loading.types.StickerLoading;
import org.daylight.jda.functionality.saving.GuildInfoSaving;
import org.daylight.jda.functionality.saving.SavingMessages;
import org.daylight.jda.utils.ExceptionHandling;
import org.daylight.jda.utils.GeneralUtils;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA.Status;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Message.Attachment;
import net.dv8tion.jda.api.entities.Message.MessageFlag;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

public class MessageListener extends ListenerAdapter {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
    @Override
    public void onMessageReceived(MessageReceivedEvent e) {
    	if(JdaSavesMain.jda.getStatus() != Status.CONNECTED) return;
    	if(e.getAuthor().isBot()) return;
    	String s = e.getMessage().getContentRaw().trim();
    	ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        if (e.getAuthor().isBot()) return;
	        String currentSaveId = "MainSave1";
	        String savingFromGuild = "1040201228682006538";
	        String savingFromChannel = "1105988534017462284";
	        boolean defaultDontUpdateAvatars = false;
//	        long copyingTo = 1132197895387500544L;
	        long firstMessage = -1;
	        long lastMessage = -1;
	        if(e.isFromGuild() && (e.getAuthor().getIdLong()==JdaSavesMain.moonlightId || e.getAuthor().getIdLong()==JdaSavesMain.daylightId)) {
	        	if(s.toLowerCase().equals("!savec")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
							ChannelsManager.save(JdaSavesMain.jda.getChannelById(GuildMessageChannel.class, savingFromChannel), savingFromGuild + "", currentSaveId, firstMessage, lastMessage, SavingProcess.newSavingProcess(e.getAuthor().getIdLong()), defaultDontUpdateAvatars);
			        		e.getChannel().sendMessage("Успешно сохранено в сохранение \"" + currentSaveId + "\"").queue();
						});
	        		});
	        	}
	        	if(s.toLowerCase().startsWith("!savec ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring(7).split(" ");
			        		if(args.length==5) {
			        			try {
			        				System.out.println(args[1]);
                                    GuildChannel channel = JdaSavesMain.jda.getChannelById(GuildChannel.class, args[1]);
					        		ChannelsManager.save(channel, args[0], args[4], Long.parseLong(args[2]), Long.parseLong(args[3]), SavingProcess.newSavingProcess(e.getAuthor().getIdLong()), defaultDontUpdateAvatars);
					        		e.getChannel().sendMessage("Чат " + JdaSavesMain.jda.getChannelById(GuildMessageChannel.class, args[1]).getAsMention() + " сохраненён в сохранение \"" + args[4] + "\"").queue();
					        		e.getChannel().sendMessage(e.getAuthor().getAsMention()).queue();
			        			} catch (NumberFormatException e1) {
			        				e.getChannel().sendMessage("Неверный формат аргументов! Порядок: сервер, канал, начало, конец, название сохранения").queue();
								}
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 5 аргуметов: сервер, канал, начало, конец, название сохранения").queue();
						});
	        		});
	        	}
	        	if(s.toLowerCase().startsWith("!savecateg ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring(11).split(" ");
			        		if(args.length==2) {
			        			Category categ = JdaSavesMain.jda.getChannelById(Category.class, args[0]);
			        			e.getChannel().sendMessage("Выполняется скачивание всей категории \"" + categ.getAsMention() + "\" в сохранение \"" + args[1] + "\"").queue();
//			        			ChannelsManager.save((GuildMessageChannel) categ, e.getGuild().getId(), args[1], SavingProcess.newSavingProcess(e.getAuthor().getIdLong()), defaultDontUpdateAvatars);
			        			e.getChannel().sendMessage("Пропускается сохранение чата категории, сохраняются только чаты внутри").queue();
			        			for(GuildChannel channel : categ.getChannels()) {
//			        				if(!(channel instanceof GuildMessageChannel)) {
//			        					e.getChannel().sendMessage("## Чат " + channel.getAsMention() + " не является GuildMessageChannel и не может быть сохранён!").queue();
//			        					continue;
//			        				}
			        				e.getChannel().sendMessage("Начато сохранение чата " + channel.getAsMention() + " в сохранение \"" + args[1] + "\"").queue();
					        		ChannelsManager.save(channel, e.getGuild().getId(), args[1], SavingProcess.newSavingProcess(e.getAuthor().getIdLong()), defaultDontUpdateAvatars);
			        			}
			        			e.getChannel().sendMessage("Сохранение чатов категории " + categ.getAsMention() + " завершено").queue();
			        			e.getChannel().sendMessage(e.getAuthor().getAsMention()).queue();
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 2 аргумета: категория, название сохранения").queue();
						});
	        		});
	        	}
	        	else if(s.toLowerCase().equals("!loadc")) {
		        	if(!References.currentlySaving) {
		        		References.executorService.submit(() -> {
		        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
//		        				System.out.println(sticker.download());
//	        					File f = sticker.downloadToFile(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Tests\\thing"+GeneralUtils.getFileExtention(sticker.getUrl()))).get();
//	        					e.getChannel().sendFiles(FileUpload.fromData(f)).queue();
								
								LoadingMessages.loadChannel(savingFromGuild, savingFromChannel, (GuildMessageChannel) e.getChannel(), currentSaveId); //, 1131459434342797343L, -1); // 1098964458136674430L
								e.getChannel().sendMessage("Успешно выполнена загрузка из сохранения \"" + currentSaveId + "\"").queue();
							});
		        		});
		        		
		        	} else e.getChannel().sendMessage("В данный момент выполняется сохранение").queue();
	        	}
	        	if(s.toLowerCase().startsWith("!loadc ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring(7).split(" ");
			        		GuildMessageChannel channel = (GuildMessageChannel) e.getChannel();
			        		if(args.length==4) {
			        			channel = JdaSavesMain.jda.getChannelById(GuildMessageChannel.class, args[3]);
			        		}
			        		if(args.length==3 || args.length==4) {
			        			try {
			        				Long.parseLong(args[0]);
			        				Long.parseLong(args[1]);
			        				LoadingMessages.loadChannel(args[0], args[1], channel, args[2]); //, 1131459434342797343L, -1); // 1098964458136674430L
					        		e.getChannel().sendMessage("Успешно выполнена загрузка из сохранения \"" + args[2] + "\"").queue();
			        			} catch (NumberFormatException e1) {
			        				e.getChannel().sendMessage("Неверный формат аргументов! Порядок: исходные сервер, канал, название сохранения, [канал назначения]").queue();
								}
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 3-4 аргумета: исходные сервер, канал, название сохранения, [канал назначения]").queue();
						});
	        		});
	        	}
	        	else if(s.toLowerCase().startsWith("!serversave ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring(12).split(" ");
			        		if(args.length==2) {
								GuildInfoSaving.saveServerGeneralData(JdaSavesMain.jda.getGuildById(args[0]), args[1], true);
				        		e.getChannel().sendMessage("Данные сервера успешно сохранены").queue();
				        		e.getChannel().sendMessage(e.getAuthor().getAsMention()).queue();
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 2 аргумета: id сервера и id сохранения").queue();
						});
	        		});
	        	}
	        	else if(s.toLowerCase().startsWith("!fullsave ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring("!fullsave ".length()).split(" ");
			        		if(args.length==1) {
                                MessageBuffer replyTo = new MessageBuffer(e.getGuildChannel().asTextChannel(), 5);
			        			SavingProcess sp = SavingProcess.newSavingProcess(e.getAuthor().getIdLong());
			        			e.getChannel().sendMessage("Выполняется сохранение, ID процесса: " + sp.getId()).queue();
								GuildInfoSaving.saveServerGeneralData(e.getGuild(), args[0], true);
				        		log.info("Основные данные сервера успешно сохранены");
				        		e.getChannel().sendMessage("Основные данные сервера успешно сохранены").queue();
				        		ChannelsManager.save(e.getGuild(), args[0], replyTo, sp, true);
				        		e.getChannel().sendMessage(e.getAuthor().getAsMention()).queue();
                                replyTo.shutdown();
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 1 аргумет: id сервера").queue();
						}, () -> {
		        			References.currentlySaving = false;
		        		}, "Произошла ошибка при сохранении сервера:");
	        		});
	        	}
	        	else if(s.toLowerCase().startsWith("!generalsave ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring("!generalsave ".length()).split(" ");
			        		if(args.length==1) {
			        			SavingProcess sp = SavingProcess.newSavingProcess(e.getAuthor().getIdLong());
			        			e.getChannel().sendMessage("Выполняется сохранение основных данных, ID процесса: " + sp.getId()).queue();
								GuildInfoSaving.saveServerGeneralData(e.getGuild(), args[0], true);
				        		log.info("Основные данные сервера успешно сохранены");
				        		e.getChannel().sendMessage("Основные данные сервера успешно сохранены").queue();
//				        		ChannelsManager.save(e.getGuild(), args[0], e.getGuildChannel(), sp, true);
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 1 аргумет: id сервера").queue();
						}, () -> {
		        			References.currentlySaving = false;
		        		}, "Произошла ошибка при сохранении сервера:");
	        		});
	        	}
	        	else if(s.toLowerCase().startsWith("!savestop ")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				String[] args = s.substring(10).split(" ");
			        		if(args.length==1) {
			        			try {
				        			SavingProcess sp = References.findProcess(Integer.parseInt(args[0]));
				        			if(sp==null) e.getChannel().sendMessage("Такого процесса не существует!").queue();
				        			else {
				        				sp.setShouldBeRunning(false);
				        			}
			        			} catch (NumberFormatException e1) {
			        				e.getChannel().sendMessage("Аргумент должен быть числом!").queue();
								}
			        		} else e.getChannel().sendMessage("Неверное колличество аргументов! Требуется 1 аргумет: id процесса").queue();
						}, () -> {
		        			References.currentlySaving = false;
		        		}, "Произошла ошибка при остановке процесса:");
	        		});
	        	}
	        	else if(s.toLowerCase().startsWith("!test")) {
	        		References.executorService.submit(() -> {
	        			ExceptionHandling.executeOrPrintToChannel(e.getGuildChannel(), () -> {
	        				
//	        				Attachment att = e.getJDA().getGuildById("1040201228682006538").getChannelById(GuildMessageChannel.class, "").retrieveMessageById("").complete().getAttachments().get(0);
//	        				att.getProxy().downloadToPath(Path.of("D:\\Stuff\\Misc\\DevResources\\AlternativeDscImageDownloader\\image1.png"));
	        				
	        				if(true) return;
	        				
	        				e.getMessage().reply("Идёт подсчёт...").queue();
	        				int counter = 0;
	        				for(GuildChannel c : e.getGuild().getChannels()) {
	        					counter += LoadingMessages.countChannelMessages("1040201228682006538", c.getId(), "MainSave1");
	        				}
	        				List<ThreadChannel> threads = new ArrayList<>();
	        				List<Long> threadIds = new ArrayList<>();
	        				ChannelsManager.getAllPossibleThreads(e.getGuild(), threadIds, threads);
	        				for(ThreadChannel c : threads) {
//	        					counter += c.getTotalMessageCount();
	        					counter += LoadingMessages.countChannelMessages("1040201228682006538", c.getId(), "MainSave1");
	        				}
	        				System.out.println(counter);
	        				e.getMessage().reply(counter + "").queue();
	        				
//	        				MemberRolesLoading.getInstance().loadItems("MainSave1", savingFromGuild, "1192843447137218580");
//	        				ChannelLoading.getInstance().sortRoles("MainSave1", savingFromGuild, "1192843447137218580", true);
	        				
//	        				RoleLoading.getInstance().sortRoles("MainSave1", savingFromGuild, "1192843447137218580", true);
////	        			RoleLoading.getInstance().loadItem("MainSave1", savingFromGuild, "1130209058549411991", "1177329785962233926");
////	        			ChannelLoading.getInstance().loadItem("MainSave1", savingFromGuild, e.getGuild().getId(), "1040201228682006543");
//	        				e.getMessage().reply("Успешно завершено").queue();
	        				
//	        				JdaSavesMain.jda.getGuildById(1098964457281048576L).createForumChannel("A name").complete();
//	        				JdaSavesMain.jda.getGuildById(1130209058549411991L).createCopyOfChannel(JdaSavesMain.jda.getGuildById(1040201228682006538L).getForumChannelById(1112123921584619530L)).complete();
//	        				try {
//								System.out.println(References.getStickersDir("MainSave1").getCanonicalPath());
//							} catch (IOException e1) {
//								e1.printStackTrace();
//							}
//	        				GeneralUtils.findFileByName(References.getStickersDir("MainSave1"), "772974519786799113");
	        				if(true) return;
	        				
	        				MessageCreateBuilder b = new MessageCreateBuilder();
	        				EmbedBuilder eb = new EmbedBuilder();
	        				eb.setTitle("Плитка в Ембеде");
	        				eb.setDescription("Прокатит ли");
	        				eb.addField("Особенно", "так", false);
	        				eb.setImage("https://cdn.discordapp.com/attachments/1131291969474273344/1132599067374002247/final.png");
	        				eb.setUrl("https://discord.com");
	        				b.addEmbeds(eb.build());
	        				eb.setImage("https://cdn.discordapp.com/attachments/1131291969474273344/1132599071501205574/final.png");
	        				b.addEmbeds(eb.build());
//	        				eb.setImage("https://cdn.discordapp.com/attachments/1131291969474273344/1132618818959712306/final.png");
//	        				b.addEmbeds(eb.build());
//	        				eb.setImage("https://cdn.discordapp.com/attachments/1131291969474273344/1131656597878345799/final.png");
//	        				b.addEmbeds(eb.build());
	        				e.getChannel().sendMessage(b.build()).queue();
	        				//SystemMessage sysMessage = (SystemMessage)
//	    	        		TextChannel channel = JdaSavesMain.jda.getTextChannelById(1106306251836620900L);
//	    	        		Message message = channel.retrieveMessageById(1132598661331816458L).complete();
//	    	        		System.out.println(message.getType());
//	    	        		if(message.getMessageReference()!=null) {
//	    	        			System.out.println(message.getMessageReference());
//	    	        			System.out.println(message.getMessageReference().getMessageId());
//	    	        			System.out.println(channel.retrieveMessageById(message.getMessageReference().getMessageId()).complete().getContentRaw());
//	    	        		}
//	    	    			for (MessageFlag flag : message.getFlags()) {
//	    	    				System.out.println(flag.getValue());
//	    	    			}
//	    		        	MessageHistory mh = MessageHistory.getHistoryAfter(e.getGuild().getTextChannelById(1040201229042720814L), "1131666810375258235").complete();
//	    		        	System.out.println(mh.size());
//	    		        	for (Message m : mh.getRetrievedHistory()) {
//	    		        		System.out.println(m.getContentDisplay());
//	    		        	}
//	    		        	EmbedBuilder eb = new EmbedBuilder();
//	    		        	eb.setImage("attachment://thing.mp4");
//	    		        	MessageCreateBuilder b = new MessageCreateBuilder();
//	    		        	b.addEmbeds(eb.build());
//	    		        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\tests\\meme.mp4"), "thing.mp4"));
//	    		        	e.getChannel().sendMessage(b.build()).queue();
	    	//	        	eb.setAuthor("Для примера Андерхелл", null, "https://cdn.discordapp.com/attachments/1131291969474273344/1131304092854124644/final.png");
	    	//	        	eb.setDescription("Текст"); // https://tenor.com/view/creatures-of-sonaria-sonaria-gif-27151586
	    	//	        	MessageCreateBuilder b = new MessageCreateBuilder();
	    	////	        	b.addEmbeds(eb.build());
	    	////	        	b.addEmbeds(eb2.build());
	    	////	        	b.addEmbeds(eb.build());
	    	//	        	
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava1.png").setImage("attachment://image1.png").build());
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava2.png").setImage("attachment://image2.png").build());
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava3.png").setImage("attachment://image3.png").build());
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava4.png").setImage("attachment://image4.png").build());
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava5.png").setImage("attachment://image5.png").build());
	    	//	        	b.addEmbeds(new EmbedBuilder().setAuthor("Тест", null, "attachment://ava6.png").setImage("attachment://image5.png").build());
	    	//	        	
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\Attachments\\2\\1107406258010591362\\0.png"), "ava1.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\UserAvatars\\732528325938905150\\final.png"), "image1.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\Attachments\\2\\1107406258010591362\\0.png"), "ava2.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\UserAvatars\\732528325938905150\\final.png"), "image2.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\Attachments\\2\\1107406258010591362\\0.png"), "ava3.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\UserAvatars\\732528325938905150\\final.png"), "image3.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\Attachments\\2\\1107406258010591362\\0.png"), "ava4.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\UserAvatars\\732528325938905150\\final.png"), "image4.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\Attachments\\2\\1107406258010591362\\0.png"), "ava5.png"));
	    	//	        	b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\Data\\Files\\UserAvatars\\732528325938905150\\final.png"), "image5.png"));
	    	//	        	
	    	//	        	// also check same file names case
	    	//	        	
	    	//	        	e.getChannel().sendMessage(b.build()).queue();
	    	//	        	eb.setImage("https://media.discordapp.net/attachments/1040201229042720814/1102357798337130647/image0.gif"); //https://tenor.com/view/creatures-of-sonaria-sonaria-gif-27151586");
	    		        	//e.getChannel().sendMessageEmbeds(eb.build()).queue();
	    		        	
	    	//	        	MessageCreateBuilder b = new MessageCreateBuilder();
	    	//	        	b.addEmbeds(eb.build());
	    	//	        	b.addEmbeds(eb.build());
	    	//	        	b.addEmbeds(eb.build());
	    	//	        	MessageCreateBuilder b2 = new MessageCreateBuilder();
	    	//	        	Message m = e.getChannel().sendMessage(b.build()).complete();
	    	//	        	System.out.println(m.getEmbeds().size());
	    	//	        	if(m.getEmbeds().size() > 1) {
	    	//	        		b2.addEmbeds(m.getEmbeds().get(1));
	    	//	        		e.getChannel().sendMessage(b2.build()).queue();
	    	//	        	}
	    	//	        	StickerUnion sticker = JdaSavesMain.jda.retrieveSticker(StickerSnowflake.fromId(754108890559283200L)).complete();
	    	//	        	((GuildMessageChannel) e.getChannel()).sendStickers(e.getJDA().getGuildById(1040201228682006538L).getStickerById(889029648669868062L)).queue();
	    	//	        	((GuildMessageChannel) e.getChannel()).sendMessage("Тест").setStickers(Sticker.fromId(749044136589393960L)).complete(); // e.getJDA().retrieveSticker(StickerSnowflake.fromId(749044136589393960L)).complete()).queue(); // getGuildById(1040201228682006538L).getStickerById(889029648669868062L)).queue();
						});
	        		});
	        	}
	        }
    	});
    }
}
