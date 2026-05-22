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

package com.watabou.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.ScreenUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.zip.Deflater;

public class ScreenshotUtils {

	public static final String SCREENSHOT_DIR = "screenshots/";
	public static final String FILENAME_PREFIX = "screenshot_";
	public static final String FILENAME_EXT = ".png";
	// Includes milliseconds (SSS) so rapid successive captures don't collide on the same filename.
	private static final String TIMESTAMP_PATTERN = "yyyyMMdd_HHmmss_SSS";

	// Captures the current frame buffer and saves it as a PNG inside SCREENSHOT_DIR.
	// Returns the absolute path of the saved file, or null if the graphics context is not ready.
	public static String capture() {
		int width = Gdx.graphics.getBackBufferWidth();
		int height = Gdx.graphics.getBackBufferHeight();
		if (width <= 0 || height <= 0) {
			return null;
		}

		Pixmap pixmap = ScreenUtils.getFrameBufferPixmap(0, 0, width, height);
		try {
			FileHandle file = FileUtils.getFileHandle(SCREENSHOT_DIR + generateFilename(new Date()));
			// flipY = true because OpenGL's frame buffer origin is bottom-left while PNG is top-left.
			PixmapIO.writePNG(file, pixmap, Deflater.DEFAULT_COMPRESSION, true);
			return file.file().getAbsolutePath();
		} finally {
			pixmap.dispose();
		}
	}

	// Package-private so unit tests can verify naming without touching the GPU.
	static String generateFilename(Date time) {
		SimpleDateFormat fmt = new SimpleDateFormat(TIMESTAMP_PATTERN, Locale.ROOT);
		return FILENAME_PREFIX + fmt.format(time) + FILENAME_EXT;
	}
}
