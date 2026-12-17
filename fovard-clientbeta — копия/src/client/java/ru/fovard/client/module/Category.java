package ru.fovard.client.module;

public enum Category {
	PVP("Pvp"),
	VISUALS("Visuals"),
	UTILS("Utils"),
	MISC("Misc");

	private final String title;

	Category(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}
}
