/*
 * Copyright (c) 2015 Kendanware
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * 3. Neither the name of onegui, Kendanware nor the names of its
 *    contributors may be used to endorse or promote products derived from
 *    this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.kendanware.onegui.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ScreenTest {

    private OneGui oneGui;

    @Before
    public void setUp() {
        this.oneGui = new OneGui();
    }

    @After
    public void tearDown() {
        this.oneGui.shutdown();
    }

    @Test
    public void testConstructorWithId() {
        final Screen screen = new Screen(this.oneGui, "screen");

        assertEquals("screen", screen.getId());
        assertSame(this.oneGui, screen.getOneGui());
        assertNull(screen.getParent());
        assertTrue(screen.getChildren().isEmpty());
    }

    @Test
    public void testConstructorGeneratesId() {
        final Screen screen = new Screen(this.oneGui);

        assertNotNull(screen.getId());
        assertFalse(screen.getId().trim().isEmpty());
        assertSame(this.oneGui, screen.getOneGui());
        assertNull(screen.getParent());
    }

    @Test
    public void testGeneratedIdsAreUnique() {
        assertFalse(new Screen(this.oneGui).getId().equals(new Screen(this.oneGui).getId()));
    }

    @Test
    public void testInvalidId() {
        for (final String id : new String[] { null, "", "   " }) {
            try {
                new Screen(this.oneGui, id);
                fail("Expected IllegalArgumentException for id: " + id);
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }
    }

    @Test
    public void testNullOneGui() {
        try {
            new Screen(null, "screen");
            fail("Expected IllegalStateException");
        } catch (final IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testIsContainer() {
        assertTrue(new Screen(this.oneGui, "screen") instanceof Container);
    }

    @Test
    public void testChildrenAreAddedAndOneGuiIsInherited() {
        final Screen screen = new Screen(this.oneGui, "screen");
        final Container container = new Container(screen, "container");
        final Component component = new Component(container, "component");

        assertEquals(1, screen.getChildren().size());
        assertSame(container, screen.getChildren().get(0));
        assertSame(screen, container.getParent());
        assertSame(this.oneGui, container.getOneGui());
        assertSame(this.oneGui, component.getOneGui());
    }

    @Test
    public void testChildIdMustBeUniqueInScreen() {
        final Screen screen = new Screen(this.oneGui, "screen");
        new Container(screen, "container");

        for (final String id : new String[] { "container", "screen" }) {
            try {
                new Component(screen, id);
                fail("Expected IllegalArgumentException for id: " + id);
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }
    }

    @Test
    public void testScreensAreIndependent() {
        final Screen first = new Screen(this.oneGui, "first");
        final Screen second = new Screen(this.oneGui, "second");
        final Container child = new Container(first, "child");

        assertEquals(1, first.getChildren().size());
        assertTrue(second.getChildren().isEmpty());

        // Same id is allowed in a different screen
        final Container other = new Container(second, "child");
        assertSame(second, other.getParent());
        assertSame(first, child.getParent());
    }

    @Test
    public void testRemoveComponent() {
        final Screen screen = new Screen(this.oneGui, "screen");
        final Container container = new Container(screen, "container");
        final Component component = new Component(container, "component");

        screen.removeComponent(component);
        assertTrue(container.getChildren().isEmpty());
        assertEquals(1, screen.getChildren().size());

        screen.removeComponent(container);
        assertTrue(screen.getChildren().isEmpty());
    }

    @Test
    public void testAddAndRemoveScreenInOneGui() {
        final Screen screen = new Screen(this.oneGui, "screen");

        this.oneGui.addScreen(screen);
        try {
            this.oneGui.addScreen(screen);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }

        this.oneGui.removeScreen(screen);
        this.oneGui.addScreen(screen);
    }
}
