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

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FileUtilsTest {

	@Test
	public void childDirectoryPathAddsSeparatorForRootParent() {
		assertEquals("game1/", FileUtils.childDirectoryPath("", "game1"));
	}

	@Test
	public void childDirectoryPathKeepsExistingForwardSeparator() {
		assertEquals("saves/game1/", FileUtils.childDirectoryPath("saves/", "game1"));
	}

	@Test
	public void childDirectoryPathKeepsExistingBackslashSeparator() {
		assertEquals("saves\\game1/", FileUtils.childDirectoryPath("saves\\", "game1"));
	}

	@Test
	public void childDirectoryPathAddsMissingNestedSeparator() {
		assertEquals("saves/game1/", FileUtils.childDirectoryPath("saves", "game1"));
	}
}
