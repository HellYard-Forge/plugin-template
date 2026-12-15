package net.hellyard.plugintemplate.paper;

/*
 * PluginTemplate
 * Copyright (C) 2026 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

import java.io.IOException;
import java.util.logging.Level;
import net.hellyard.plugintemplate.paper.config.MainConfig;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Provides the Paper plugin entry point and configuration lifecycle.
 *
 * <p>Register services, commands and listeners after configuration loads successfully.
 *
 * @author creatorfromhell
 * @since 0.1.0
 */
public final class PluginTemplatePlugin extends JavaPlugin {
  private MainConfig configuration;

  /** Loads configuration and initializes plugin functionality. */
  @Override
  public void onEnable() {
    configuration = new MainConfig(this);
    try {
      reloadConfiguration();
    } catch (IOException | RuntimeException exception) {
      getLogger().log(Level.SEVERE, "Unable to load configuration", exception);
      getServer().getPluginManager().disablePlugin(this);
      return;
    }
    // Register services, commands and listeners here.
  }

  /** Releases plugin-owned resources. */
  @Override
  public void onDisable() {
    // Stop tasks and close services here.
  }

  /**
   * Reloads the main configuration from disk.
   *
   * @throws IOException if configuration loading fails
   */
  public void reloadConfiguration() throws IOException {
    configuration.load();
  }

  /**
   * Returns the main configuration wrapper.
   *
   * @return main configuration
   */
  public MainConfig configuration() {
    return configuration;
  }
}
