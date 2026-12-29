package dev.anchur.client.chunkfinder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class SettingGroup implements Iterable<Setting<?>> {
   public final String name;
   private final List<Setting<?>> settings = new ArrayList<>();

   SettingGroup(String name) {
      this.name = name;
   }

   public <T> Setting<T> add(Setting<T> setting) {
      this.settings.add(setting);
      return setting;
   }

   @Override
   public Iterator<Setting<?>> iterator() {
      return this.settings.iterator();
   }
}
