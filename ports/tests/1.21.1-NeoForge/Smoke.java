package com.heishan.keybindconflict.client;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import static org.lwjgl.glfw.GLFW.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import static com.mojang.blaze3d.platform.InputConstants.*;
@EventBusSubscriber(modid="keybindconflictmenu")
public class Smoke {
 static int ticks,stage;
 static Minecraft mc;
 static void key(int k){
   mc.keyboardHandler.keyPress(mc.getWindow().getWindow(),k,0,1,0);
   mc.keyboardHandler.keyPress(mc.getWindow().getWindow(),k,0,0,0);
 }
 static void choose(Screen s,String name,boolean click) throws Exception {
    var f=ConflictMenuScreen.class.getDeclaredField("entries");f.setAccessible(true);
    var entries=(java.util.List<ConflictEntry>)f.get(s);
    int i=0;while(!entries.get(i).mapping().getName().equals(name))i++;
    if(click){var top=ConflictMenuScreen.class.getDeclaredField("listTop");top.setAccessible(true);s.mouseClicked(s.width/2,top.getInt(s)+24*i+6,0);}
    else for(int j=0;j<i;j++)s.mouseScrolled(0,0,0,-1);
 }
 static void icons(Screen s, int count) throws Exception {
  var f=ConflictMenuScreen.class.getDeclaredField("icons");f.setAccessible(true);
  var l=ModIcons.class.getDeclaredField("logos");l.setAccessible(true);
  var map=(java.util.Map<?,?>)l.get(f.get(s));System.out.println("TEST textures="+map);
  if(map.size()!=count)throw new AssertionError();
 }
 static void bind(String name,int k){java.util.Arrays.stream(mc.options.keyMappings).filter(m->m.getName().equals(name)).findFirst().orElseThrow().setKey(Type.KEYSYM.getOrCreate(k));}
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){
   if(++ticks%30!=0)return;
   mc=Minecraft.getInstance();var s=mc.screen;
   System.out.println("TEST stage="+stage+" screen="+s);
   try {
    if(ticks>1600){mc.stop();return;}
    if(stage==0 && (s instanceof TitleScreen || s instanceof AccessibilityOnboardingScreen)){stage++; CreateWorldScreen.openFresh(mc,s);}
    else if(stage==1 && s instanceof CreateWorldScreen){stage++;var m=CreateWorldScreen.class.getDeclaredMethod("onCreate");m.setAccessible(true);m.invoke(s);}
    else if(stage==2 && mc.player!=null && s==null){
      InputSmoke.verify(mc, Type.KEYSYM, () -> mc.screen != null);
      mc.options.keySocialInteractions.setKey(Type.KEYSYM.getOrCreate(KEY_O));bind("key.betterbamboocane.open_settings",KEY_O);
      bind("key.betterbamboocane.toggle_features",KEY_J);
      bind("key.moreswitchtracker.open_settings",KEY_J);
      KeyMapping.resetMapping();stage++;key(KEY_O);
    } else if(stage==3){icons(s,1);choose(s,"key.betterbamboocane.open_settings",false);var menu=(ConflictMenuScreen)s;if(mc.screen!=s)throw new AssertionError();stage++;key(KEY_O);}
    else if(stage==4){if(s==null||!s.getClass().getName().contains("betterbamboocane"))throw new AssertionError();mc.setScreen(null);stage++;key(KEY_O);}
    else if(stage==5){choose(s,"key.socialInteractions",false);stage++;key(GLFW_KEY_ENTER);}
    else if(stage==6){mc.setScreen(null);stage++;key(KEY_J);}
    else if(stage==7){icons(s,2); var f=ConflictMenuScreen.class.getDeclaredField("listTop");f.setAccessible(true);
       choose(s,"key.moreswitchtracker.open_settings",true);stage++;
    } else if(stage==8){if(!s.getClass().getName().contains("moreswitches"))throw new AssertionError();
       mc.setScreen(null);stage++;
       mc.options.keySocialInteractions.setKey(Type.KEYSYM.getOrCreate(KEY_U));
       bind("key.betterbamboocane.open_settings",KEY_U);KeyMapping.resetMapping();key(KEY_U);
    } else if(stage==9){if(!(s instanceof ConflictMenuScreen))throw new AssertionError();key(KEY_ESCAPE);stage++;}
    else if(stage==10){if(s!=null)throw new AssertionError();bind("key.betterbamboocane.open_settings",KEY_O);KeyMapping.resetMapping();key(KEY_O);stage++;}
    else if(stage==11){if(!s.getClass().getName().contains("betterbamboocane"))throw new AssertionError();System.out.println("TEST PASS");mc.stop();}
   } catch(Throwable t){t.printStackTrace();mc.stop();}
 }
}
