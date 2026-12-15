package net.hellyard.plugintemplate.api.config;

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

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.settings.Settings;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Loads, updates, and saves a BoostedYAML configuration document.
 *
 * <p>A configuration owns one file, a bundled defaults stream supplier, and the settings used by
 * BoostedYAML to load and update it. Subclasses select their own versioning route and updater
 * options; the caller controls reload timing and handles I/O errors. The existing document is
 * retained if loading fails, preventing a failed reload from discarding the in-memory settings.
 *
 * <p>This class is intended for administrator-editable configuration files. It preserves custom
 * values and comments according to the supplied updater settings.
 *
 * @author creatorfromhell
 * @since 0.1.0
 */
public class YamlConfig {
  private final File file;
  private final Supplier<InputStream> resource;
  private final Settings[] settings;
  private YamlDocument yaml;

  /**
   * Creates a configuration definition without opening the file yet.
   *
   * @param directory directory holding the user configuration
   * @param name name of the configuration file
   * @param resource supplier of a fresh defaults stream for each load
   * @param settings loader, updater, and other BoostedYAML settings
   */
  public YamlConfig(
      File directory, String name, Supplier<InputStream> resource, Settings... settings) {
    this.file = new File(Objects.requireNonNull(directory), Objects.requireNonNull(name));
    this.resource = Objects.requireNonNull(resource);
    this.settings = Objects.requireNonNull(settings).clone();
  }

  /**
   * Loads this configuration and applies the configured BoostedYAML updater.
   *
   * <p>Creates a missing file from bundled defaults and retains any pre-existing file on normal
   * reload. Loader and updater options determine whether new defaults and comments are merged.
   *
   * @throws IOException if the bundled resource is missing or the file cannot be read or updated
   */
  public void load() throws IOException {
    try (InputStream defaults = resource.get()) {
      if (defaults == null) {
        throw new IOException("Missing bundled defaults for " + file.getName());
      }
      YamlDocument loaded = YamlDocument.create(file, defaults, settings);
      yaml = loaded;
    }
  }

  /**
   * Returns the current BoostedYAML document.
   *
   * @return the loaded document
   * @throws IllegalStateException if this configuration has not been loaded yet
   */
  public YamlDocument yaml() {
    if (yaml == null) {
      throw new IllegalStateException("Configuration has not been loaded: " + file.getName());
    }
    return yaml;
  }

  /**
   * Returns the current document using the QuickShop-style accessor name.
   *
   * @return the loaded document
   */
  public YamlDocument getYaml() {
    return yaml();
  }

  /**
   * Saves the current document back to its original file.
   *
   * @throws IOException if the save fails
   */
  public void save() throws IOException {
    yaml().save();
  }

  /**
   * Replaces comments above an existing YAML route.
   *
   * @param route dotted YAML route
   * @param comments comment lines without leading hash characters
   */
  public void setComment(String route, List<String> comments) {
    Objects.requireNonNull(comments);
    if (yaml().contains(route)) {
      yaml().getBlock(route).setComments(comments);
    }
  }

  /**
   * Replaces the comment above an existing YAML route.
   *
   * @param route dotted YAML route
   * @param comment comment text without a leading hash character
   */
  public void setComment(String route, String comment) {
    setComment(route, List.of(comment));
  }

  /**
   * Returns the configuration file on disk.
   *
   * @return backing file
   */
  public File file() {
    return file;
  }
}
