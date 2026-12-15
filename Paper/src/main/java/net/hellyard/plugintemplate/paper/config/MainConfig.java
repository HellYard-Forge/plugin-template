package net.hellyard.plugintemplate.paper.config;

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

import dev.dejvokep.boostedyaml.dvs.versioning.BasicVersioning;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;
import net.hellyard.plugintemplate.api.config.YamlConfig;
import net.hellyard.plugintemplate.paper.PluginTemplatePlugin;

/**
 * Loads and updates the main PluginTemplate settings using BoostedYAML.
 *
 * <p>Missing options are merged from the bundled config.yml when the configuration version changes.
 * Existing values, comments, and unrecognized custom routes are retained. The version marker is
 * maintained by BoostedYAML and must not be edited manually.
 *
 * @author creatorfromhell
 * @since 0.1.0
 */
public final class MainConfig extends YamlConfig {
  /**
   * Creates the main settings document with automatic, versioned updates.
   *
   * @param plugin owning Paper plugin
   */
  public MainConfig(PluginTemplatePlugin plugin) {
    super(
        plugin.getDataFolder(),
        "config.yml",
        () -> plugin.getResource("config.yml"),
        LoaderSettings.builder().setAutoUpdate(true).build(),
        UpdaterSettings.builder()
            .setAutoSave(true)
            .setKeepAll(true)
            .setVersioning(new BasicVersioning("config.version"))
            .build());
  }
}
