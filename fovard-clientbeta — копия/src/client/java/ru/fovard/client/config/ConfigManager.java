package ru.fovard.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import ru.fovard.FovardMod;
import ru.fovard.client.hud.HudPositionManager;
import ru.fovard.client.module.Module;
import ru.fovard.client.module.ModuleManager;
import ru.fovard.client.setting.BindToggleSetting;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.KeybindSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;
import ru.fovard.client.setting.Setting;
import ru.fovard.client.setting.StringSetting;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Path configPath;

	public ConfigManager() {
		this.configPath = FabricLoader.getInstance().getConfigDir().resolve("fovard-client.json");
	}

	public void save(ModuleManager moduleManager) {
		JsonObject root = new JsonObject();
		JsonObject modulesJson = new JsonObject();

		for (Module module : moduleManager.getModules()) {
			JsonObject modObj = new JsonObject();
			modObj.addProperty("enabled", module.isEnabled());
			modObj.addProperty("keyCode", module.getKeyCode());

			JsonObject settingsObj = new JsonObject();
			for (Setting setting : module.getSettings()) {
				if (setting instanceof BooleanSetting boolSetting) {
					settingsObj.addProperty(setting.getName(), boolSetting.getValue());
				} else if (setting instanceof ModeSetting modeSetting) {
					settingsObj.addProperty(setting.getName(), modeSetting.getMode());
				} else if (setting instanceof NumberSetting numSetting) {
					settingsObj.addProperty(setting.getName(), numSetting.getValue());
				} else if (setting instanceof KeybindSetting keySetting) {
					settingsObj.addProperty(setting.getName(), keySetting.getKeyCode());
				} else if (setting instanceof StringSetting strSetting) {
					settingsObj.addProperty(setting.getName(), strSetting.getValue());
				} else if (setting instanceof BindToggleSetting bindToggle) {
					JsonObject btObj = new JsonObject();
					btObj.addProperty("enabled", bindToggle.isEnabled());
					btObj.addProperty("keyCode", bindToggle.getKeyCode());
					settingsObj.add(setting.getName(), btObj);
				}
			}

			modObj.add("settings", settingsObj);
			modulesJson.add(module.getName(), modObj);
		}

		root.add("modules", modulesJson);

		JsonObject hudJson = new JsonObject();
		for (var entry : HudPositionManager.getElements().entrySet()) {
			if (entry.getValue().initialized) {
				JsonObject posObj = new JsonObject();
				posObj.addProperty("x", entry.getValue().x);
				posObj.addProperty("y", entry.getValue().y);
				hudJson.add(entry.getKey(), posObj);
			}
		}
		root.add("hudPositions", hudJson);

		try {
			Files.createDirectories(configPath.getParent());
			try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
				GSON.toJson(root, writer);
			}
		} catch (IOException e) {
			FovardMod.LOGGER.error("Failed to save fovard client config", e);
		}
	}

	public void load(ModuleManager moduleManager) {
		if (!Files.exists(configPath)) {
			return;
		}

		try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);
			if (root == null || !root.has("modules") || !root.get("modules").isJsonObject()) {
				return;
			}

			JsonObject modulesJson = root.getAsJsonObject("modules");
			for (Module module : moduleManager.getModules()) {
				if (!modulesJson.has(module.getName()) || !modulesJson.get(module.getName()).isJsonObject()) {
					continue;
				}

				JsonObject modObj = modulesJson.getAsJsonObject(module.getName());
				if (modObj.has("enabled") && modObj.get("enabled").isJsonPrimitive()) {
					module.setEnabled(modObj.get("enabled").getAsBoolean());
				}
				if (modObj.has("keyCode") && modObj.get("keyCode").isJsonPrimitive()) {
					module.setKeyCode(modObj.get("keyCode").getAsInt());
				}

				if (!modObj.has("settings") || !modObj.get("settings").isJsonObject()) {
					continue;
				}
				JsonObject settingsObj = modObj.getAsJsonObject("settings");
				for (Setting setting : module.getSettings()) {
					if (!settingsObj.has(setting.getName())) {
						continue;
					}
					JsonElement val = settingsObj.get(setting.getName());
					if (setting instanceof BooleanSetting boolSetting && val.isJsonPrimitive()) {
						boolSetting.setValue(val.getAsBoolean());
					} else if (setting instanceof ModeSetting modeSetting && val.isJsonPrimitive()) {
						modeSetting.setMode(val.getAsString());
					} else if (setting instanceof NumberSetting numSetting && val.isJsonPrimitive()) {
						numSetting.setValue(val.getAsDouble());
					} else if (setting instanceof KeybindSetting keySetting && val.isJsonPrimitive()) {
						keySetting.setKeyCode(val.getAsInt());
					} else if (setting instanceof StringSetting strSetting && val.isJsonPrimitive()) {
						strSetting.setValue(val.getAsString());
					} else if (setting instanceof BindToggleSetting bindToggle && val.isJsonObject()) {
						JsonObject btObj = val.getAsJsonObject();
						if (btObj.has("enabled") && btObj.get("enabled").isJsonPrimitive()) {
							bindToggle.setEnabled(btObj.get("enabled").getAsBoolean());
						}
						if (btObj.has("keyCode") && btObj.get("keyCode").isJsonPrimitive()) {
							bindToggle.setKeyCode(btObj.get("keyCode").getAsInt());
						}
					}
				}
			}

			if (root.has("hudPositions") && root.get("hudPositions").isJsonObject()) {
				JsonObject hudJson = root.getAsJsonObject("hudPositions");
				for (var entry : hudJson.entrySet()) {
					if (entry.getValue().isJsonObject()) {
						JsonObject posObj = entry.getValue().getAsJsonObject();
						if (posObj.has("x") && posObj.has("y")) {
							HudPositionManager.setSavedPos(
									entry.getKey(),
									posObj.get("x").getAsInt(),
									posObj.get("y").getAsInt()
							);
						}
					}
				}
			}
		} catch (Exception e) {
			FovardMod.LOGGER.error("Failed to load fovard client config", e);
		}
	}
}
