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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScreenshotUtils {
	
	private static final String SCREENSHOT_DIR = "screenshots";
	
	public static String saveScreenshot() {
		try {
			final FileHandle file = getScreenshotFile();
			if (file == null) {
				return null;
			}
			
			final Pixmap pixmap = readPixels();
			Thread writer = new Thread(new Runnable() {
				@Override
				public void run() {
					try {
						PixmapIO.writePNG(file, pixmap);
						Gdx.app.log("Screenshot", "Saved screenshot to " + file.path());
						Game.runOnRenderThread(new Callback() {
							@Override
							public void call() {
								GLog.p(Messages.get(ScreenshotUtils.class, "saved", file.path()));
							}
						});
					} catch (Exception e) {
						Game.reportException(e);
					} finally {
						pixmap.dispose();
					}
				}
			}, "Screenshot Writer");
			writer.start();
			
			return file.path();
		} catch (Exception e) {
			Game.reportException(e);
			return null;
		}
	}
	
	private static FileHandle getScreenshotFile() {
		try {
			String userHome = System.getProperty("user.home");
			if (userHome == null || userHome.isEmpty()) {
				userHome = ".";
			}
			
			File dir = new File(userHome, SCREENSHOT_DIR);
			if (!dir.exists() && !dir.mkdirs()) {
				return null;
			}
			
			String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS", Locale.US).format(new Date());
			String filename = "shattered_pixel_dungeon_" + timestamp + ".png";
			return Gdx.files.absolute(new File(dir, filename).getAbsolutePath());
		} catch (Exception e) {
			Game.reportException(e);
			return null;
		}
	}
	
	private static Pixmap readPixels() {
		int width = Gdx.graphics.getBackBufferWidth();
		int height = Gdx.graphics.getBackBufferHeight();
		byte[] pixels = ScreenUtils.getFrameBufferPixels(0, 0, width, height, true);
		
		Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
		BufferUtils.copy(pixels, 0, pixmap.getPixels(), pixels.length);
		return pixmap;
	}
}
