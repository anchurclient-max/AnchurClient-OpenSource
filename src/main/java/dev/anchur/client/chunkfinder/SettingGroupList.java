package dev.anchur.client.chunkfinder;

import java.util.ArrayList;
import java.util.List;

public final class SettingGroupList {
   private final List<SettingGroup> groups = new ArrayList<>();

   public SettingGroupList() {
      this.groups.add(new SettingGroup("General"));
   }

   public SettingGroup getGeneral() {
      return this.groups.get(0);
   }

   public SettingGroup addGroup(String name) {
      SettingGroup g = new SettingGroup(name);
      this.groups.add(g);
      return g;
   }

   public List<Setting<?>> all() {
      List<Setting<?>> out = new ArrayList<>();

      for (SettingGroup g : this.groups) {
         for (Setting<?> s : g) {
            out.add(s);
         }
      }

      return out;
   }
}
