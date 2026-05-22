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

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ScreenshotUtilsTest {

	private Locale originalLocale;
	private TimeZone originalTimeZone;

	@Before
	public void setUp() {
		// Pin locale and time zone so timestamp formatting is deterministic across CI machines.
		originalLocale = Locale.getDefault();
		originalTimeZone = TimeZone.getDefault();
		Locale.setDefault(Locale.US);
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}

	@After
	public void tearDown() {
		Locale.setDefault(originalLocale);
		TimeZone.setDefault(originalTimeZone);
	}

	// Helper: construct a UTC Date for deterministic tests.
	private static Date utcDate(int year, int month1to12, int day, int hour, int min, int sec) {
		return utcDate(year, month1to12, day, hour, min, sec, 0);
	}

	// Helper with explicit millisecond control, for collision-avoidance tests.
	private static Date utcDate(int year, int month1to12, int day, int hour, int min, int sec, int millis) {
		Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
		cal.clear();
		cal.set(year, month1to12 - 1, day, hour, min, sec);
		cal.set(Calendar.MILLISECOND, millis);
		return cal.getTime();
	}

	// --- Filename structure ---

	@Test
	public void filenameStartsWithExpectedPrefix() {
		String name = ScreenshotUtils.generateFilename(new Date());
		assertTrue("Filename should start with screenshot_ but was: " + name,
				name.startsWith("screenshot_"));
	}

	@Test
	public void filenameEndsWithPngExtension() {
		String name = ScreenshotUtils.generateFilename(new Date());
		assertTrue("Filename should end with .png but was: " + name,
				name.endsWith(".png"));
	}

	@Test
	public void filenameHasExpectedTotalLength() {
		// "screenshot_" (11) + "yyyyMMdd_HHmmss_SSS" (19) + ".png" (4) = 34 chars
		String name = ScreenshotUtils.generateFilename(new Date());
		assertEquals("Filename length mismatch: " + name, 34, name.length());
	}

	// --- Determinism ---

	@Test
	public void sameInputProducesSameOutput() {
		Date t = utcDate(2026, 5, 22, 14, 30, 15);
		assertEquals(ScreenshotUtils.generateFilename(t),
				ScreenshotUtils.generateFilename(t));
	}

	@Test
	public void differentSecondsProduceDifferentFilenames() {
		Date t1 = utcDate(2026, 5, 22, 14, 30, 15);
		Date t2 = utcDate(2026, 5, 22, 14, 30, 16);
		assertNotEquals(ScreenshotUtils.generateFilename(t1),
				ScreenshotUtils.generateFilename(t2));
	}

	// --- Golden value (exact format pinning) ---

	@Test
	public void knownTimestampMatchesExpectedFilename() {
		Date t = utcDate(2026, 5, 22, 14, 30, 15, 789);
		assertEquals("screenshot_20260522_143015_789.png",
				ScreenshotUtils.generateFilename(t));
	}

	// --- Collision avoidance (regression for the rapid-press bug) ---

	@Test
	public void differentMillisecondsInSameSecondProduceDifferentFilenames() {
		// Reproduces the rapid-press scenario: 5 captures inside the same second.
		// Before the SSS precision fix, these all returned the same filename and
		// silently overwrote each other on disk.
		Date t1 = utcDate(2026, 5, 22, 14, 30, 15, 100);
		Date t2 = utcDate(2026, 5, 22, 14, 30, 15, 200);
		assertNotEquals(ScreenshotUtils.generateFilename(t1),
				ScreenshotUtils.generateFilename(t2));
	}

	// --- Locale safety (digit shape must stay arabic) ---

	@Test
	public void formattingIsIndependentOfDefaultLocale() {
		// Arabic locale would normally use Eastern-Arabic digits in some formatters;
		// generateFilename must stay locale-neutral.
		Locale.setDefault(new Locale("ar", "EG"));
		Date t = utcDate(2026, 5, 22, 14, 30, 15, 789);
		assertEquals("screenshot_20260522_143015_789.png",
				ScreenshotUtils.generateFilename(t));
	}

	// --- Null contract ---

	@Test
	public void nullDateThrowsNullPointerException() {
		assertThrows(NullPointerException.class,
				() -> ScreenshotUtils.generateFilename(null));
	}

	// --- Constant regression guards ---

	@Test
	public void screenshotDirConstantIsStable() {
		assertEquals("screenshots/", ScreenshotUtils.SCREENSHOT_DIR);
	}

	@Test
	public void filenamePrefixConstantIsStable() {
		assertEquals("screenshot_", ScreenshotUtils.FILENAME_PREFIX);
	}

	@Test
	public void filenameExtensionConstantIsStable() {
		assertEquals(".png", ScreenshotUtils.FILENAME_EXT);
	}
}
