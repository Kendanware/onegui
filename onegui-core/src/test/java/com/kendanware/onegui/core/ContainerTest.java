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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ContainerTest {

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

    @Test
    public void testConstructorGeneratesId() {
        final Container container = new Container(this.screen);

        assertNotNull(container.getId());
        assertFalse(container.getId().trim().isEmpty());
        assertSame(this.screen, container.getParent());
        assertSame(this.oneGui, container.getOneGui());
    }

    @Test
    public void testConstructorWithId() {
        final Container container = new Container(this.screen, "container");

        assertEquals("container", container.getId());
        assertSame(this.screen, container.getParent());
        assertSame(this.oneGui, container.getOneGui());
    }

    @Test
    public void testGeneratedIdsAreUnique() {
        assertFalse(new Container(this.screen).getId().equals(new Container(this.screen).getId()));
    }

    @Test
    public void testNullParent() {
        try {
            new Container(null, "container");
            fail("Expected exception");
        } catch (final RuntimeException e) {
            // expected
        }
    }

    @Test
    public void testDuplicateId() {
        new Container(this.screen, "container");

        try {
            new Container(this.screen, "container");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testInvalidId() {
        for (final String id : new String[] { null, "", "   " }) {
            try {
                new Container(this.screen, id);
                fail("Expected IllegalArgumentException for id: " + id);
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }
    }

    @Test
    public void testNewContainerHasNoChildren() {
        final Container container = new Container(this.screen, "container");

        assertNotNull(container.getChildren());
        assertTrue(container.getChildren().isEmpty());
    }

    @Test
    public void testConstructorRegistersInParent() {
        final Container container = new Container(this.screen, "container");

        assertEquals(1, this.screen.getChildren().size());
        assertSame(container, this.screen.getChildren().get(0));
    }

    @Test
    public void testChildComponentIsRegistered() {
        final Container container = new Container(this.screen, "container");
        final Component component = new Component(container, "c1");

        assertEquals(1, container.getChildren().size());
        assertSame(component, container.getChildren().get(0));
    }

    @Test
    public void testChildrenKeepInsertionOrder() {
        final Container container = new Container(this.screen, "container");
        final Component c1 = new Component(container, "c1");
        final Component c2 = new Component(container, "c2");
        final Component c3 = new Component(container, "c3");

        final List<Component> children = container.getChildren();
        assertEquals(3, children.size());
        assertSame(c1, children.get(0));
        assertSame(c2, children.get(1));
        assertSame(c3, children.get(2));
    }

    @Test
    public void testAddComponentTwiceOnlyAddsOnce() {
        final Container container = new Container(this.screen, "container");
        final Component component = new Component(container, "c1");

        container.addComponent(component);

        assertEquals(1, container.getChildren().size());
    }

    @Test
    public void testChildrenIsUnmodifiable() {
        final Container container = new Container(this.screen, "container");
        final Component component = new Component(container, "c1");

        try {
            container.getChildren().add(new Component(this.screen, "c2"));
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        try {
            container.getChildren().remove(component);
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        try {
            new Container(this.screen, "empty").getChildren().add(component);
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetChildrenReturnsSnapshot() {
        final Container container = new Container(this.screen, "container");
        new Component(container, "c1");

        final List<Component> before = container.getChildren();
        new Component(container, "c2");

        assertEquals(1, before.size());
        assertEquals(2, container.getChildren().size());
    }

    @Test
    public void testRemoveComponent() {
        final Container container = new Container(this.screen, "container");
        final Component c1 = new Component(container, "c1");
        final Component c2 = new Component(container, "c2");

        container.removeComponent(c1);

        assertEquals(1, container.getChildren().size());
        assertSame(c2, container.getChildren().get(0));
    }

    @Test
    public void testRemoveComponentFreesId() {
        final Container container = new Container(this.screen, "container");
        final Component c1 = new Component(container, "c1");

        container.removeComponent(c1);

        // The id can be used again
        assertEquals("c1", new Component(container, "c1").getId());
    }

    @Test
    public void testRemoveUnknownComponent() {
        final Container container = new Container(this.screen, "container");
        final Component c1 = new Component(container, "c1");
        final Component other = new Component(this.screen, "other");

        container.removeComponent(other);

        assertEquals(1, container.getChildren().size());
        assertSame(c1, container.getChildren().get(0));
        assertTrue(this.screen.getChildren().contains(other));
    }

    @Test
    public void testRemoveComponentFromNestedContainer() {
        final Container outer = new Container(this.screen, "outer");
        final Container inner = new Container(outer, "inner");
        final Component component = new Component(inner, "c1");

        outer.removeComponent(component);

        assertTrue(inner.getChildren().isEmpty());
        assertEquals(1, outer.getChildren().size());
        assertSame(inner, outer.getChildren().get(0));
    }

    @Test
    public void testRemoveComponentFromDeeplyNestedContainerViaScreen() {
        final Container outer = new Container(this.screen, "outer");
        final Container middle = new Container(outer, "middle");
        final Container inner = new Container(middle, "inner");
        final Component component = new Component(inner, "c1");
        final Component sibling = new Component(inner, "c2");

        this.screen.removeComponent(component);

        assertEquals(1, inner.getChildren().size());
        assertSame(sibling, inner.getChildren().get(0));
    }

    @Test
    public void testRemoveContainerRemovesItsSubtree() {
        final Container container = new Container(this.screen, "container");
        final Component child = new Component(container, "c1");

        this.screen.removeComponent(container);

        assertTrue(this.screen.getChildren().isEmpty());

        // The removed subtree is left intact
        assertEquals(1, container.getChildren().size());
        assertSame(child, container.getChildren().get(0));

        // Ids of the whole subtree are free to use again in the screen
        final Container newContainer = new Container(this.screen, "container");
        final Component newChild = new Component(newContainer, "c1");
        assertEquals("container", newContainer.getId());
        assertEquals("c1", newChild.getId());
        assertEquals(1, this.screen.getChildren().size());
        assertSame(newContainer, this.screen.getChildren().get(0));
    }

    @Test
    public void testRemoveFromEmptyContainer() {
        final Container container = new Container(this.screen, "container");

        container.removeComponent(new Component(this.screen, "c1"));

        assertTrue(container.getChildren().isEmpty());
    }

    @Test
    public void testConcurrentAddComponent() throws Exception {
        final Container container = new Container(this.screen, "container");
        final int threads = 8;
        final int perThread = 50;
        final CountDownLatch start = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(threads);
        final AtomicInteger errors = new AtomicInteger();

        for (int t = 0; t < threads; t++) {
            final int thread = t;
            new Thread(() -> {
                try {
                    start.await();
                    for (int i = 0; i < perThread; i++) {
                        new Component(container, "c-" + thread + "-" + i);
                    }
                } catch (final Throwable e) {
                    errors.incrementAndGet();
                } finally {
                    done.countDown();
                }
            }).start();
        }

        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertEquals(0, errors.get());
        assertEquals(threads * perThread, container.getChildren().size());
    }
}
