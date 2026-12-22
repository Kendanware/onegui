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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import com.kendanware.onegui.core.assets.AssetHolder;
import com.kendanware.onegui.core.style.Style;

@RunWith(Enclosed.class)
public class OneGuiTest {

    private static InputStream stream(final String data) throws IOException {
        return new ByteArrayInputStream(data.getBytes("UTF-8"));
    }

    /**
     * Stream that records whether it has been closed
     */
    private static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed;

        TrackingInputStream(final String data) throws IOException {
            super(data.getBytes("UTF-8"));
        }

        @Override
        public void close() throws IOException {
            this.closed = true;
            super.close();
        }
    }

    public static class Basics {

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
        public void testDefaultAssetHolder() {
            assertNotNull(this.oneGui.getAssetHolder());
        }

        @Test
        public void testCustomAssetHolder() {
            final AssetHolder assetHolder = new AssetHolder(new GraphicsSettings());
            final OneGui custom = new OneGui(assetHolder);
            try {
                assertSame(assetHolder, custom.getAssetHolder());
            } finally {
                custom.shutdown();
            }
        }

        @Test
        public void testNoStylesInitially() {
            assertTrue(this.oneGui.getStyles().isEmpty());
        }

        @Test(expected = UnsupportedOperationException.class)
        public void testStylesAreUnmodifiable() {
            this.oneGui.getStyles().put("style", null);
        }

        @Test
        public void testExecute() throws InterruptedException {
            final CountDownLatch latch = new CountDownLatch(1);
            final AtomicReference<Thread> thread = new AtomicReference<>();

            this.oneGui.execute(new Runnable() {
                @Override
                public void run() {
                    thread.set(Thread.currentThread());
                    latch.countDown();
                }
            });

            assertTrue(latch.await(5, TimeUnit.SECONDS));
            assertNotNull(thread.get());
            assertNotSame(Thread.currentThread(), thread.get());
        }

        @Test(expected = RejectedExecutionException.class)
        public void testExecuteAfterShutdown() {
            this.oneGui.shutdown();
            this.oneGui.execute(new Runnable() {
                @Override
                public void run() {
                }
            });
        }

        @Test
        public void testAddStylesClosesStream() throws IOException {
            final TrackingInputStream inputStream = new TrackingInputStream("a { width: 1px; }");
            this.oneGui.addStyles(inputStream);

            assertTrue(inputStream.closed);
        }

        @Test
        public void testAddStylesClosesStreamOnError() throws IOException {
            final TrackingInputStream inputStream = new TrackingInputStream("a { unknown: 1px; }");
            try {
                this.oneGui.addStyles(inputStream);
                fail();
            } catch (final IllegalArgumentException e) {
                // expected
            }

            assertTrue(inputStream.closed);
        }

        @Test
        public void testAddStylesMerges() throws IOException {
            this.oneGui.addStyles("a { width: 1px; }");
            this.oneGui.addStyles("b { width: 2px; }");

            assertEquals(2, this.oneGui.getStyles().size());
        }

        @Test
        public void testAddStylesOverwritesSameName() throws IOException {
            this.oneGui.addStyles("a { width: 1px; }");
            this.oneGui.addStyles("a { width: 2px; }");

            assertEquals(1, this.oneGui.getStyles().size());
            assertEquals(new Dimension("2px"), this.oneGui.getStyles().get("a").getWidth());
        }

        @Test
        public void testRemoveUnknownStyle() throws IOException {
            this.oneGui.addStyles("a { width: 1px; }");
            this.oneGui.removeStyle("unknown");

            assertEquals(1, this.oneGui.getStyles().size());
        }
    }

    @RunWith(Parameterized.class)
    public static class AddStyles {

        @Parameters(name = "{0}: {1}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { "string", "a { width: 10px; }" }, //
                    { "stream", "a { width: 10px; }" }, //
                    { "string", "// comment\na {\n\twidth: 10px;\n}\n" }, //
                    { "stream", "// comment\na {\n\twidth: 10px;\n}\n" }, //
                    { "string", "a,b{width:10px;}" }, //
                    { "stream", "a,b{width:10px;}" } });
        }

        private final String method;
        private final String data;

        private OneGui oneGui;

        public AddStyles(final String method, final String data) {
            this.method = method;
            this.data = data;
        }

        @Before
        public void setUp() {
            this.oneGui = new OneGui();
        }

        @After
        public void tearDown() {
            this.oneGui.shutdown();
        }

        private void add() throws IOException {
            if ("string".equals(this.method)) {
                this.oneGui.addStyles(this.data);
            } else {
                this.oneGui.addStyles(stream(this.data));
            }
        }

        @Test
        public void testAddAndRemove() throws IOException {
            this.add();

            final Style style = this.oneGui.getStyles().get("a");
            assertNotNull(style);
            assertEquals(new Dimension("10px"), style.getWidth());

            this.oneGui.removeStyle("a");
            assertNull(this.oneGui.getStyles().get("a"));
        }
    }

    @RunWith(Parameterized.class)
    public static class AddStylesInvalid {

        @Parameters(name = "{0}: {1}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { "string", "a { unknown: 10px; }" }, //
                    { "stream", "a { unknown: 10px; }" }, //
                    { "string", "a { width: 10px }" }, //
                    { "stream", "a { width: 10px }" }, //
                    { "string", "width: 10px;" }, //
                    { "stream", "width: 10px;" }, //
                    { "string", "{ width: 10px; }" }, //
                    { "stream", "{ width: 10px; }" } });
        }

        private final String method;
        private final String data;

        public AddStylesInvalid(final String method, final String data) {
            this.method = method;
            this.data = data;
        }

        @Test
        public void testInvalid() throws IOException {
            final OneGui oneGui = new OneGui();
            try {
                try {
                    if ("string".equals(this.method)) {
                        oneGui.addStyles(this.data);
                    } else {
                        oneGui.addStyles(stream(this.data));
                    }
                    fail();
                } catch (final IllegalArgumentException e) {
                    // expected
                }
                assertTrue(oneGui.getStyles().isEmpty());
            } finally {
                oneGui.shutdown();
            }
        }
    }

    @RunWith(Parameterized.class)
    public static class Screens {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { { "screen" }, { "main" }, { "a-b_c 1" } });
        }

        private final String id;

        private OneGui oneGui;

        public Screens(final String id) {
            this.id = id;
        }

        @Before
        public void setUp() {
            this.oneGui = new OneGui();
        }

        @After
        public void tearDown() {
            this.oneGui.shutdown();
        }

        /**
         * Verifies that a screen with the given id is registered: adding another
         * screen with the same id must be rejected.
         */
        private void assertIdRegistered(final String screenId) {
            try {
                this.oneGui.addScreen(new Screen(this.oneGui, screenId));
                fail("Id should be registered: " + screenId);
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }

        /**
         * Verifies that no screen with the given id is registered: adding a
         * screen with that id must succeed. NOTE: this registers the id.
         */
        private void assertIdNotRegistered(final String screenId) {
            this.oneGui.addScreen(new Screen(this.oneGui, screenId));
        }

        @Test
        public void testAddScreen() {
            assertIdNotRegistered(this.id);
            assertIdRegistered(this.id);
        }

        @Test
        public void testAddScreenGeneratedId() {
            final Screen first = new Screen(this.oneGui);
            final Screen second = new Screen(this.oneGui);
            this.oneGui.addScreen(first);
            this.oneGui.addScreen(second);

            assertIdRegistered(first.getId());
            assertIdRegistered(second.getId());
        }

        @Test
        public void testAddSameScreenTwice() {
            final Screen screen = new Screen(this.oneGui, this.id);
            this.oneGui.addScreen(screen);
            try {
                this.oneGui.addScreen(screen);
                fail();
            } catch (final IllegalArgumentException e) {
                // expected
            }
        }

        @Test
        public void testAddScreenWithDuplicateId() {
            this.oneGui.addScreen(new Screen(this.oneGui, this.id));
            assertIdRegistered(this.id);
        }

        @Test
        public void testAddScreenAfterRemove() {
            final Screen screen = new Screen(this.oneGui, this.id);
            this.oneGui.addScreen(screen);
            assertIdRegistered(this.id);
            this.oneGui.removeScreen(screen);

            this.oneGui.addScreen(screen);
            assertIdRegistered(this.id);
        }

        @Test
        public void testRemoveScreenFreesId() {
            final Screen screen = new Screen(this.oneGui, this.id);
            this.oneGui.addScreen(screen);
            assertIdRegistered(this.id);

            this.oneGui.removeScreen(screen);

            assertIdNotRegistered(this.id);
            assertIdRegistered(this.id);
        }

        @Test
        public void testRemoveScreenNotAdded() {
            final String otherId = this.id + "-other";
            this.oneGui.addScreen(new Screen(this.oneGui, this.id));

            this.oneGui.removeScreen(new Screen(this.oneGui, otherId));

            assertIdRegistered(this.id);
            assertIdNotRegistered(otherId);
        }

        @Test
        public void testRemoveScreenWhenNothingAdded() {
            this.oneGui.removeScreen(new Screen(this.oneGui, this.id));

            assertIdNotRegistered(this.id);
            assertIdRegistered(this.id);
        }
    }
}
