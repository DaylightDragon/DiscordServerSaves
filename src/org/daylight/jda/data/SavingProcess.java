package org.daylight.jda.data;

public class SavingProcess {
	private int id;
	private long authorId;
	private boolean shouldBeRunning = true;
	
	private SavingProcess(int id, long authorId) {
		this.id = id;
		this.authorId = authorId;
	}
	
	public static SavingProcess newSavingProcess(long authorId) {
		int i = 0;
		while (true) {
			if(References.findProcess(i)==null) break;
			i++;
		}
		SavingProcess sp = new SavingProcess(i, authorId);
		References.savingProcesses.add(sp);
		return sp;
	}

	public boolean shouldBeRunning() {
		return shouldBeRunning;
	}

	public void setShouldBeRunning(boolean shouldBeRunning) {
		this.shouldBeRunning = shouldBeRunning;
	}

	public int getId() {
		return id;
	}

	public long getAuthorId() {
		return authorId;
	}
}
