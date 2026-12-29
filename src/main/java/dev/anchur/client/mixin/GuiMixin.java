package dev.anchur.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anchur.client.config.Settings;
import dev.anchur.client.module.Modules;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_266;
import net.minecraft.class_270;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_5250;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_329.class})
public class GuiMixin {
   @Unique
   private int anchurclient$row;

   @Inject(
      method = {"method_1757"},
      at = {@At("HEAD")}
   )
   private void anchurclient$resetRows(class_332 g, class_266 objective, CallbackInfo ci) {
      this.anchurclient$row = 0;
   }

   @WrapOperation(
      method = {"method_55439"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_268;method_1142(Lnet/minecraft/class_270;Lnet/minecraft/class_2561;)Lnet/minecraft/class_5250;"
      )}
   )
   private class_5250 anchurclient$fakeStats(class_270 team, class_2561 name, Operation<class_5250> op) {
      class_5250 original = (class_5250)op.call(new Object[]{team, name});
      if (!Modules.FAKE_STATS.isEnabled()) {
         return original;
      } else {
         String[] values = new String[]{Settings.fakeMoney, Settings.fakeShards, Settings.fakeKills, Settings.fakeDeaths, Settings.fakePlaytime};
         if (this.anchurclient$row >= values.length) {
            return original;
         } else {
            String full = original.getString();
            int start = -1;

            for (int i = 0; i < full.length(); i++) {
               char ch = full.charAt(i);
               if (ch == 167 && i + 1 < full.length()) {
                  i++;
               } else if (Character.isDigit(ch) || ch == '-' && i + 1 < full.length() && Character.isDigit(full.charAt(i + 1))) {
                  start = i;
                  break;
               }
            }

            if (start < 0) {
               return original;
            } else {
               String value = values[this.anchurclient$row++];
               if (value != null && !value.isBlank()) {
                  List<Object[]> parts = new ArrayList<>();
                  original.method_27658((style, sx) -> {
                     if (!sx.isEmpty()) {
                        parts.add(new Object[]{sx, style});
                     }

                     return Optional.empty();
                  }, class_2583.field_24360);
                  class_5250 out = class_2561.method_43473();
                  int remaining = start;
                  class_2583 numberStyle = original.method_10866();

                  for (Object[] p : parts) {
                     String s = (String)p[0];
                     class_2583 st = (class_2583)p[1];
                     if (remaining < s.length()) {
                        numberStyle = st;
                        if (remaining > 0) {
                           out.method_10852(class_2561.method_43470(s.substring(0, remaining)).method_10862(st));
                        }
                        break;
                     }

                     out.method_10852(class_2561.method_43470(s).method_10862(st));
                     remaining -= s.length();
                  }

                  out.method_10852(class_2561.method_43470(value.trim()).method_10862(numberStyle));
                  return out;
               } else {
                  return original;
               }
            }
         }
      }
   }
}
