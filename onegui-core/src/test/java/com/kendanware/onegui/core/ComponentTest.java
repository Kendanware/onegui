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

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.kendanware.onegui.core.events.ClickedEvent;
import com.kendanware.onegui.core.events.FocusEvent;
import com.kendanware.onegui.core.events.HoverEvent;
import com.kendanware.onegui.core.style.Style;

public class ComponentTest {

    private OneGui oneGui;
    private Screen screen;

    @Before
    public void setUp() {
        this.oneGui = new OneGui();
        this.screen = new Screen(this.oneGui, "screen");
    }

    @After
    public void tearDown() {
        this.oneGui.shutdown();
    }

    /** Waits until all queued tasks have run (the executor may have several threads). */
    private void await(final CountDownLatch latch) throws InterruptedException {
        assertTrue("Timeout waiting for event", latch.await(5, TimeUnit.SECONDS));
    }

    /** Gives asynchronous events time to (incorrectly) arrive. */
    private void settle() throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        // Tasks are queued in order, but may run in parallel; sleep a little as well
        this.oneGui.execute(latch::countDown);
        await(latch);
        Thread.sleep(100);
    }

    @Test
    public void testConstructorGeneratesId() {
        final Component component = new Component(this.screen);

        assertNotNull(component.getId());
        assertFalse(component.getId().trim().isEmpty());
        assertSame(this.screen, component.getParent());
        assertSame(this.oneGui, component.getOneGui());
    }

    @Test
    public void testConstructorWithId() {
        final Component component = new Component(this.screen, "c1");

        assertEquals("c1", component.getId());
        assertSame(this.screen, component.getParent());
        assertSame(this.oneGui, component.getOneGui());
    }

    @Test
    public void testGeneratedIdsAreUnique() {
        assertFalse(new Component(this.screen).getId().equals(new Component(this.screen).getId()));
    }

    @Test
    public void testRegisteredInParent() {
        final Component component = new Component(this.screen, "c1");

        assertTrue(this.screen.getChildren().contains(component));
    }

    @Test
    public void testNullParent() {
        try {
            new Component(null, "c1");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testInvalidId() {
        for (final String id : new String[] { null, "", "   " }) {
            try {
                new Component(this.screen, id);
                fail("Expected IllegalArgumentException for id: " + id);
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }
    }

    @Test
    public void testDuplicateId() {
        new Component(this.screen, "c1");

        try {
            new Component(this.screen, "c1");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testDuplicateIdInNestedContainer() {
        final Container container = new Container(this.screen, "container");
        new Component(container, "c1");

        try {
            new Component(this.screen, "c1");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testNestedComponentFindsOneGui() {
        final Container container = new Container(this.screen, "container");
        final Component component = new Component(container, "c1");

        assertSame(container, component.getParent());
        assertSame(this.oneGui, component.getOneGui());
    }

    @Test
    public void testNullParentWithOneGui() {
        try {
            new Component(this.oneGui, null, "x");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testStyle() {
        final Component component = new Component(this.screen, "c1");
        assertNull(component.getStyle());

        final Style style = new Style(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        component.setStyle(style);
        assertSame(style, component.getStyle());

        component.setStyle(null);
        assertNull(component.getStyle());
    }

    @Test
    public void testFocus() {
        final Component component = new Component(this.screen, "c1");
        assertFalse(component.hasFocus());

        component.setFocus(true);
        assertTrue(component.hasFocus());

        component.setFocus(false);
        assertFalse(component.hasFocus());
    }

    @Test
    public void testClickEvent() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<String> ids = new CopyOnWriteArrayList<>();
        final CountDownLatch latch = new CountDownLatch(2);

        component.addClickedEventListener(id -> {
            ids.add(id);
            latch.countDown();
        });

        component.click();
        component.click();

        await(latch);
        assertEquals(2, ids.size());
        assertEquals("c1", ids.get(0));
    }

    @Test
    public void testClickEventRemovedListener() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<String> ids = new CopyOnWriteArrayList<>();
        final ClickedEvent listener = ids::add;

        component.addClickedEventListener(listener);
        component.removeClickedEventListener(listener);
        component.click();

        settle();
        assertTrue(ids.isEmpty());
    }

    @Test
    public void testSameListenerAddedTwiceIsCalledOnce() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<String> ids = new CopyOnWriteArrayList<>();
        final ClickedEvent listener = ids::add;

        component.addClickedEventListener(listener);
        component.addClickedEventListener(listener);
        component.click();

        settle();
        assertEquals(1, ids.size());
    }

    @Test
    public void testFocusEvent() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<String> events = new CopyOnWriteArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);

        component.addFocusEventListener((id, focus) -> {
            events.add(id + ":" + focus);
            latch.countDown();
        });

        component.setFocus(true);
        await(latch);
        assertEquals(1, events.size());
        assertEquals("c1:true", events.get(0));
    }

    @Test
    public void testFocusEventOnlyFiredOnChange() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<Boolean> events = new CopyOnWriteArrayList<>();

        component.addFocusEventListener((id, focus) -> events.add(focus));

        // Initial value is false, so no change
        component.setFocus(false);
        component.setFocus(true);
        component.setFocus(true);

        settle();
        assertEquals(1, events.size());
        assertTrue(events.get(0));
    }

    @Test
    public void testFocusEventRemovedListener() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<Boolean> events = new CopyOnWriteArrayList<>();
        final FocusEvent listener = (id, focus) -> events.add(focus);

        component.addFocusEventListener(listener);
        component.removeFocusEventListener(listener);
        component.setFocus(true);

        settle();
        assertTrue(events.isEmpty());
    }

    @Test
    public void testHoverEvent() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<String> events = new CopyOnWriteArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);

        component.addHoverEventListener((id, over) -> {
            events.add(id + ":" + over);
            latch.countDown();
        });

        component.hover(true);
        await(latch);
        assertEquals(1, events.size());
        assertEquals("c1:true", events.get(0));
    }

    @Test
    public void testHoverEventOnlyFiredOnChange() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<Boolean> events = new CopyOnWriteArrayList<>();

        component.addHoverEventListener((id, over) -> events.add(over));

        component.hover(false);
        component.hover(true);
        component.hover(true);

        settle();
        assertEquals(1, events.size());
        assertTrue(events.get(0));
    }

    @Test
    public void testHoverEventRemovedListener() throws Exception {
        final Component component = new Component(this.screen, "c1");
        final List<Boolean> events = new CopyOnWriteArrayList<>();
        final HoverEvent listener = (id, over) -> events.add(over);

        component.addHoverEventListener(listener);
        component.removeHoverEventListener(listener);
        component.hover(true);

        settle();
        assertTrue(events.isEmpty());
    }

    @Test
    public void testRemoveNullListeners() {
        final Component component = new Component(this.screen, "c1");

        try {
            component.removeClickedEventListener(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            // expected
        }
        try {
            component.removeFocusEventListener(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            // expected
        }
        try {
            component.removeHoverEventListener(null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testToString() {
        final Component component = new Component(this.screen, "c1");

        assertEquals("Component [id=c1, class=Component]", component.toString());
    }
}
