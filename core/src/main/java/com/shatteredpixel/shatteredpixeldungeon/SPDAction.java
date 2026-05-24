/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.badlogic.gdx.Input;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class SPDAction extends GameAction {

	protected SPDAction( String name ){
		super( name );
	}

	//--New references to existing actions from GameAction
	public static final GameAction NONE  = GameAction.NONE;
	public static final GameAction BACK  = GameAction.BACK;

	public static final GameAction LEFT_CLICK   = GameAction.LEFT_CLICK;
	public static final GameAction RIGHT_CLICK  = GameAction.RIGHT_CLICK;
	public static final GameAction MIDDLE_CLICK = GameAction.MIDDLE_CLICK;
	//--

	public static final GameAction N            = new SPDAction("n");
	public static final GameAction W            = new SPDAction("w");
	public static final GameAction S            = new SPDAction("s");
	public static final GameAction E            = new SPDAction("e");
	public static final GameAction NW           = new SPDAction("nw");
	public static final GameAction NE           = new SPDAction("ne");
	public static final GameAction SW           = new SPDAction("sw");
	public static final GameAction SE           = new SPDAction("se");
	public static final GameAction WAIT_OR_PICKUP   = new SPDAction("wait_or_pickup");

	public static final GameAction INVENTORY    = new SPDAction("inventory");
	public static final GameAction INVENTORY_SELECTOR   = new SPDAction("inventory_selector");
	public static final GameAction QUICKSLOT_SELECTOR   = new SPDAction("quickslot_selector");
	public static final GameAction QUICKSLOT_1  = new SPDAction("quickslot_1");
	public static final GameAction QUICKSLOT_2  = new SPDAction("quickslot_2");
	public static final GameAction QUICKSLOT_3  = new SPDAction("quickslot_3");
	public static final GameAction QUICKSLOT_4  = new SPDAction("quickslot_4");
	public static final GameAction QUICKSLOT_5  = new SPDAction("quickslot_5");
	public static final GameAction QUICKSLOT_6  = new SPDAction("quickslot_6");

	public static final GameAction BAG_1        = new SPDAction("bag_1");
	public static final GameAction BAG_2        = new SPDAction("bag_2");
	public static final GameAction BAG_3        = new SPDAction("bag_3");
	public static final GameAction BAG_4        = new SPDAction("bag_4");
	public static final GameAction BAG_5        = new SPDAction("bag_5");

	public static final GameAction EXAMINE      = new SPDAction("examine");
	public static final GameAction WAIT         = new SPDAction("wait");
	public static final GameAction REST         = new SPDAction("rest");

	public static final GameAction TAG_ATTACK   = new SPDAction("tag_attack");
	public static final GameAction TAG_ACTION   = new SPDAction("tag_action");
	public static final GameAction TAG_LOOT     = new SPDAction("tag_loot");
	public static final GameAction TAG_RESUME   = new SPDAction("tag_resume");

	public static final GameAction CYCLE        = new SPDAction("cycle");

	public static final GameAction HERO_INFO    = new SPDAction("hero_info");
	public static final GameAction JOURNAL      = new SPDAction("journal");

	public static final GameAction ZOOM_IN      = new SPDAction("zoom_in");
	public static final GameAction ZOOM_OUT     = new SPDAction("zoom_out");

	public static final GameAction SCREENSHOT   = new SPDAction("screenshot");

	private static final LinkedHashMap<Integer, GameAction> defaultBindings = new LinkedHashMap<>();
	static {
		defaultBindings.put( Input.Keys.ESCAPE,         SPDAction.BACK );
		defaultBindings.put( Input.Keys.BACKSPACE,      SPDAction.BACK );

		defaultBindings.put( Input.Keys.W,              SPDAction.N );
		defaultBindings.put( Input.Keys.A,              SPDAction.W );
		defaultBindings.put( Input.Keys.S,              SPDAction.S );
		defaultBindings.put( Input.Keys.D,              SPDAction.E );
		defaultBindings.put( Input.Keys.SPACE,          SPDAction.WAIT_OR_PICKUP);

		defaultBindings.put( Input.Keys.UP,             SPDAction.N );
		defaultBindings.put( Input.Keys.LEFT,           SPDAction.W );
		defaultBindings.put( Input.Keys.DOWN,           SPDAction.S );
		defaultBindings.put( Input.Keys.RIGHT,          SPDAction.E );

		defaultBindings.put( Input.Keys.NUMPAD_8,       SPDAction.N );
		defaultBindings.put( Input.Keys.NUMPAD_4,       SPDAction.W );
		defaultBindings.put( Input.Keys.NUMPAD_2,       SPDAction.S );
		defaultBindings.put( Input.Keys.NUMPAD_6,       SPDAction.E );
		defaultBindings.put( Input.Keys.NUMPAD_7,       SPDAction.NW );
		defaultBindings.put( Input.Keys.NUMPAD_9,       SPDAction.NE );
		defaultBindings.put( Input.Keys.NUMPAD_1,       SPDAction.SW );
		defaultBindings.put( Input.Keys.NUMPAD_3,       SPDAction.SE );
		defaultBindings.put( Input.Keys.NUMPAD_5,       SPDAction.WAIT_OR_PICKUP );

		defaultBindings.put( Input.Keys.F,              SPDAction.INVENTORY );
		defaultBindings.put( Input.Keys.I,              SPDAction.INVENTORY );
		defaultBindings.put( Input.Keys.NUM_1,          SPDAction.QUICKSLOT_1 );
		defaultBindings.put( Input.Keys.NUM_2,          SPDAction.QUICKSLOT_2 );
		defaultBindings.put( Input.Keys.NUM_3,          SPDAction.QUICKSLOT_3 );
		defaultBindings.put( Input.Keys.NUM_4,          SPDAction.QUICKSLOT_4 );
		defaultBindings.put( Input.Keys.NUM_5,          SPDAction.QUICKSLOT_5 );
		defaultBindings.put( Input.Keys.NUM_6,          SPDAction.QUICKSLOT_6 );

		defaultBindings.put( Input.Keys.F1,             SPDAction.BAG_1 );
		defaultBindings.put( Input.Keys.F2,             SPDAction.BAG_2 );
		defaultBindings.put( Input.Keys.F3,             SPDAction.BAG_3 );
		defaultBindings.put( Input.Keys.F4,             SPDAction.BAG_4 );
		defaultBindings.put( Input.Keys.F5,             SPDAction.BAG_5 );

		defaultBindings.put( Input.Keys.E,              SPDAction.EXAMINE );
		defaultBindings.put( Input.Keys.Z,              SPDAction.REST );

		defaultBindings.put( Input.Keys.Q,              SPDAction.TAG_ATTACK );
		defaultBindings.put( Input.Keys.TAB,            SPDAction.CYCLE);
		defaultBindings.put( Input.Keys.X,              SPDAction.TAG_ACTION );
		defaultBindings.put( Input.Keys.C,              SPDAction.TAG_LOOT );
		defaultBindings.put( Input.Keys.ENTER,          SPDAction.TAG_LOOT );
		defaultBindings.put( Input.Keys.R,              SPDAction.TAG_RESUME );

		defaultBindings.put( Input.Keys.H,              SPDAction.HERO_INFO );
		defaultBindings.put( Input.Keys.J,              SPDAction.JOURNAL );

		defaultBindings.put( Input.Keys.PLUS,           SPDAction.ZOOM_IN );
		defaultBindings.put( Input.Keys.EQUALS,         SPDAction.ZOOM_IN );
		defaultBindings.put( Input.Keys.MINUS,          SPDAction.ZOOM_OUT );

		defaultBindings.put( Input.Keys.F12,            SPDAction.SCREENSHOT );
	}

	public static LinkedHashMap<Integer, GameAction> getDefaults() {
		return new LinkedHashMap<>(defaultBindings);
	}

	private static final LinkedHashMap<Integer, GameAction> defaultControllerBindings = new LinkedHashMap<>();
	static {
		defaultControllerBindings.put( Input.Keys.BUTTON_START,     SPDAction.BACK );
		defaultControllerBindings.put( Input.Keys.BUTTON_SELECT,    SPDAction.JOURNAL );

		defaultControllerBindings.put( Input.Keys.BUTTON_R2,        SPDAction.LEFT_CLICK );
		defaultControllerBindings.put( Input.Keys.BUTTON_THUMBR,    SPDAction.LEFT_CLICK );
		defaultControllerBindings.put( Input.Keys.BUTTON_L2,        SPDAction.RIGHT_CLICK );

		defaultControllerBindings.put( Input.Keys.DPAD_UP+1000,     SPDAction.TAG_ACTION );
		defaultControllerBindings.put( Input.Keys.DPAD_LEFT+1000,   SPDAction.TAG_LOOT );
		defaultControllerBindings.put( Input.Keys.DPAD_DOWN+1000,   SPDAction.TAG_RESUME );
		defaultControllerBindings.put( Input.Keys.DPAD_RIGHT+1000,  SPDAction.CYCLE );

		defaultControllerBindings.put( Input.Keys.BUTTON_THUMBL,    SPDAction.WAIT_OR_PICKUP );

		defaultControllerBindings.put( Input.Keys.BUTTON_R1,        SPDAction.ZOOM_IN );
		defaultControllerBindings.put( Input.Keys.BUTTON_L1,        SPDAction.ZOOM_OUT );

		defaultControllerBindings.put( Input.Keys.BUTTON_A,         SPDAction.TAG_ATTACK );
		defaultControllerBindings.put( Input.Keys.BUTTON_B,         SPDAction.EXAMINE );
		defaultControllerBindings.put( Input.Keys.BUTTON_X,         SPDAction.QUICKSLOT_SELECTOR );
		defaultControllerBindings.put( Input.Keys.BUTTON_Y,         SPDAction.INVENTORY_SELECTOR );
	}

	public static LinkedHashMap<Integer, GameAction> getControllerDefaults() {
		return new LinkedHashMap<>(defaultControllerBindings);
	}

	static {
		//hard bindings for android devices
		KeyBindings.addHardBinding( Input.Keys.BACK, SPDAction.BACK );
		KeyBindings.addHardBinding( Input.Keys.MENU, SPDAction.INVENTORY );

		//always dispatch arrow keys so menus can use them even if movement bindings are changed
		KeyBindings.addHardBinding( Input.Keys.UP, SPDAction.NONE );
		KeyBindings.addHardBinding( Input.Keys.DOWN, SPDAction.NONE );
		KeyBindings.addHardBinding( Input.Keys.LEFT, SPDAction.NONE );
		KeyBindings.addHardBinding( Input.Keys.RIGHT, SPDAction.NONE );

		//hard bindings for desktop fullscreen toggle
		//not bound to specific game actions, see PixelScene
		//Note that user-entered bindings can override these individually, and that's fine.
		KeyBindings.addHardBinding( Input.Keys.ALT_RIGHT, SPDAction.NONE );
		KeyBindings.addHardBinding( Input.Keys.ENTER, SPDAction.NONE );
	}

	//we only save/loads keys which differ from the default configuration.
	private static final String BINDINGS_FILE = "keybinds.dat";
	private static final String FIRST_KEYS = "first_keys";
	private static final String SECOND_KEYS = "second_keys";
	private static final String THIRD_KEYS = "third_keys";
	private static final String FIRST_CONTROLLER_KEYS = "first_keys_controller";
	private static final String SECOND_CONTROLLER_KEYS = "second_keys_controller";
	private static final String THIRD_CONTROLLER_KEYS = "third_keys_controller";
	private static final String[] KEY_SLOTS = { FIRST_KEYS, SECOND_KEYS, THIRD_KEYS };
	private static final String[] CONTROLLER_KEY_SLOTS = {
			FIRST_CONTROLLER_KEYS, SECOND_CONTROLLER_KEYS, THIRD_CONTROLLER_KEYS
	};

	private interface BindingValidator {
		boolean isValid( int key );
	}

	public static void loadBindings(){

		if (!KeyBindings.getAllBindings().isEmpty()){
			return;
		}

		try {
			Bundle b = FileUtils.bundleFromFile(BINDINGS_FILE);

			KeyBindings.setAllBindings(loadBindingSet(b, getDefaults(), KEY_SLOTS, new BindingValidator() {
				@Override
				public boolean isValid( int key ) {
					return KeyEvent.isKeyboardKey(key);
				}
			}));
			KeyBindings.setAllControllerBindings(loadBindingSet(b, getControllerDefaults(), CONTROLLER_KEY_SLOTS, new BindingValidator() {
				@Override
				public boolean isValid( int key ) {
					return ControllerHandler.icControllerKey(key);
				}
			}));

		} catch (Exception e){
			KeyBindings.setAllBindings(getDefaults());
			KeyBindings.setAllControllerBindings(getControllerDefaults());
		}

	}

	public static void saveBindings(){

		Bundle b = new Bundle();

		saveBindingSet(b, KEY_SLOTS, defaultBindings, KeyBindings.getAllBindings());
		saveBindingSet(b, CONTROLLER_KEY_SLOTS, defaultControllerBindings, KeyBindings.getAllControllerBindings());

		try {
			FileUtils.bundleToFile(BINDINGS_FILE, b);
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}

	}

	private static LinkedHashMap<Integer, GameAction> loadBindingSet( Bundle source,
			LinkedHashMap<Integer, GameAction> defaults, String[] slotNames, BindingValidator validator ) {
		LinkedHashMap<Integer, GameAction> merged = new LinkedHashMap<>();
		Bundle[] slots = new Bundle[slotNames.length];

		for (int i = 0; i < slotNames.length; i++) {
			slots[i] = source.getBundle(slotNames[i]);
		}

		for (GameAction a : allActions()){
			for (Bundle slot : slots) {
				if (slot.contains(a.name()) && validator.isValid(slot.getInt(a.name()))) {
					int key = slot.getInt(a.name());
					if (key == 0){
						break;
					}
					merged.put(key, a);
					removeNextDefaultForAction(defaults, a);
				} else {
					mergeNextDefaultForAction(defaults, merged, a);
				}
			}
		}
		return merged;
	}

	private static void saveBindingSet( Bundle destination, String[] slotNames,
			LinkedHashMap<Integer, GameAction> defaults, LinkedHashMap<Integer, GameAction> current ) {
		Bundle[] slots = new Bundle[slotNames.length];

		for (int i = 0; i < slots.length; i++) {
			slots[i] = new Bundle();
		}

		for (GameAction a : allActions()){
			int[] defaultKeys = keysForAction(defaults, a);
			int[] currentKeys = keysForAction(current, a);

			for (int i = 0; i < slots.length; i++) {
				if (currentKeys[i] != defaultKeys[i]){
					slots[i].put(a.name(), currentKeys[i]);
				}
			}
		}

		for (int i = 0; i < slots.length; i++) {
			destination.put(slotNames[i], slots[i]);
		}
	}

	private static int[] keysForAction( LinkedHashMap<Integer, GameAction> bindings, GameAction action ) {
		int[] keys = new int[3];
		int count = 0;
		for (int key : bindings.keySet()){
			if (bindings.get(key) == action){
				keys[count++] = key;
				if (count == keys.length) {
					break;
				}
			}
		}
		return keys;
	}

	private static void mergeNextDefaultForAction( LinkedHashMap<Integer, GameAction> defaults,
			LinkedHashMap<Integer, GameAction> merged, GameAction action ) {
		Iterator<Map.Entry<Integer, GameAction>> iterator = defaults.entrySet().iterator();
		while (iterator.hasNext()){
			Map.Entry<Integer, GameAction> entry = iterator.next();
			if (entry.getValue() == action){
				merged.put(entry.getKey(), entry.getValue());
				iterator.remove();
				return;
			}
		}
	}

	private static void removeNextDefaultForAction( LinkedHashMap<Integer, GameAction> defaults, GameAction action ) {
		Iterator<Map.Entry<Integer, GameAction>> iterator = defaults.entrySet().iterator();
		while (iterator.hasNext()) {
			if (iterator.next().getValue() == action) {
				iterator.remove();
				return;
			}
		}
	}
}
