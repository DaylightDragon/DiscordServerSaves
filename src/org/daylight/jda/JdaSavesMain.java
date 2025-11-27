package org.daylight.jda;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.daylight.jda.auth.SecretTokenImpl;
import org.daylight.jda.auth.TokenManager;
import org.daylight.jda.data.References;
import org.daylight.jda.listeners.MessageListener;
import org.daylight.jda.stickers.slash.SlashCommandsListener;
import org.daylight.jda.utils.logging.slf4j.Colors;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;

public class JdaSavesMain {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	public static JDA jda;
	public static final long daylightId = 1040196873715200051L;
	public static final long moonlightId = 971518210002260008L;
	public static long guildIdFrom = 1098964457281048576L;

	public static void main(String[] args) {
		init();
	}

	private static void init() {
		login();
		setUpCommands();
		References.init();
//		ChannelsManager.save(jda.getGuildById(guildIdFrom));
	}

	public static void setUpCommands() {
		List<String> listToKeep = new ArrayList<String>(Arrays.asList("load_emojis", "load_emojis", "load_roles", "load_member_roles", "load_channels", "save_general", "save_full", "stop_process"));
		List<Command> currentCommands = jda.retrieveCommands().complete();
		for (Command c : currentCommands) {
			if (!listToKeep.contains(c.getName()))
				c.delete().queue();
		}
		
		jda.upsertCommand(Commands
				.slash("save_general",
						"Сохранение основной информации о сервере, включая роли и каналы")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.BOOLEAN, "skipsomethreads", "Пропустить некоторые ветки (быстрее, но не полное сохранение)", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("save_full",
						"Сохранение основной информации о сервере, включая роли и каналы")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("load_emojis",
						"1.1 Этап, загрузка эмодзи")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.STRING, "guildfromid", "ID исходного сервера", true, true)
				.addOption(OptionType.BOOLEAN, "dontcreate", "Не создавать отсутствующие", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("load_emojis",
						"1.2 Этап, загрузка стикеров")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.STRING, "guildfromid", "ID исходного сервера", true, true)
				.addOption(OptionType.BOOLEAN, "dontcreate", "Не создавать отсутствующие", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("load_roles",
						"2 Этап, загрузка данных ролей")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.STRING, "guildfromid", "ID исходного сервера", true, true)
				.addOption(OptionType.BOOLEAN, "dontcreate", "Не создавать отсутствующие", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("load_member_roles",
						"3 Этап, загрузка ролей участников")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.STRING, "guildfromid", "ID исходного сервера", true, true)
				.addOption(OptionType.BOOLEAN, "dontcreate", "Не создавать отсутствующие", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("load_channels",
						"4 Этап, загрузка каналов")
				.addOption(OptionType.STRING, "saveid", "Название сохранения", true, true)
				.addOption(OptionType.STRING, "guildfromid", "ID исходного сервера", true, true)
				.addOption(OptionType.BOOLEAN, "dontcreate", "Не создавать отсутствующие", false, false)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
		jda.upsertCommand(Commands
				.slash("stop_process",
						"Остановка процесса по ID")
				.addOption(OptionType.NUMBER, "processid", "ID процесса", true, true)
				.setDefaultPermissions(DefaultMemberPermissions.DISABLED)
				).queue();
	}

	public static void login() {
		int[] delays = {2, 4, 8, 16, 32, 64, 128, 256, 512, 900};
		int i = 0;
		
		p1: while (true) {
			try {
				try {
				String token = TokenManager.getTokenSupplier().getToken();
				if(token == null) {
					System.exit(-1);
				}
				jda = JDABuilder.createDefault(token).enableIntents(GatewayIntent.MESSAGE_CONTENT)
						.setChunkingFilter(ChunkingFilter.ALL)
						.enableCache(CacheFlag.ROLE_TAGS)
						.setMemberCachePolicy(MemberCachePolicy.ALL)
						.enableIntents(GatewayIntent.GUILD_MEMBERS)
						// .enableCache(CacheFlag.EMOJI)
						.setStatus(OnlineStatus.IDLE).setActivity(Activity.playing("Сохранение чатов"))
						.setEventPassthrough(true)
						.addEventListeners(new SlashCommandsListener()).build();
				} catch (IllegalArgumentException e) {
					log.error(e.getLocalizedMessage());
					System.exit(-1);
				}
				jda.addEventListener(new MessageListener());
				
				int j = 0;
				while (true) {
					try {
						jda.awaitReady();
						log.info(Colors.GREEN + "" + "" + Colors.BOLD + "" + Colors.ITALIC + "" + "Channel saver " + Colors.RESET + "" + Colors.GREEN + "has fully loaded! ");
						break p1;
						//break p2;
					} catch (Throwable e) {
						e.printStackTrace();
						log.error("Problem at starting jda at stage 2: Waiting for " + delays[j] + " seconds.");
						try {
							Thread.currentThread();
							Thread.sleep(delays[j] * 1000);
						} catch (InterruptedException e1) {
							e1.printStackTrace();
						}
						if(j < delays.length) j++;
					}
				}
				
				//break p1;
			} catch (Throwable e) {
				log.error(e.getLocalizedMessage());
				log.error("Problem at starting jda at stage 1: Waiting for " + delays[i] + " seconds.");
				try {
					Thread.currentThread();
					Thread.sleep(delays[i] * 1000);
				} catch (InterruptedException e1) {
					e1.printStackTrace();
				}
				if(i < delays.length) i++;
			}
		}
	}
}
