package com.anland.consumer;

import android.view.MotionEvent;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PogoTouchpadRotationTest {
    @Test
    public void detectsPortraitSamsungPogoTouchpadOnly() {
        assertTrue(PogoTouchpadRotation.shouldRotateCapturedPad(
                "sec_touchpad_pogo", 1071f, 1763f));
        assertFalse(PogoTouchpadRotation.shouldRotateCapturedPad(
                "sec_touchpad_pogo", 1763f, 1071f));
        assertFalse(PogoTouchpadRotation.shouldRotateCapturedPad(
                "other_touchpad", 1071f, 1763f));
        assertFalse(PogoTouchpadRotation.shouldRotateCapturedPad(
                null, 1071f, 1763f));
        assertFalse(PogoTouchpadRotation.shouldRotateCapturedPad(
                "sec_touchpad_pogo", 0f, 1763f));
    }

    @Test
    public void detectsPortraitGrabbedTouchpad() {
        assertTrue(PogoTouchpadRotation.shouldRotateGrabbedPad(0, 1071, 0, 1763));
        assertFalse(PogoTouchpadRotation.shouldRotateGrabbedPad(0, 1763, 0, 1071));
        assertFalse(PogoTouchpadRotation.shouldRotateGrabbedPad(0, 1000, 0, 1000));
        assertFalse(PogoTouchpadRotation.shouldRotateGrabbedPad(0, 0, 0, 1763));
    }

    @Test
    public void rotatesPortraitPadDirections90DegreesClockwise() {
        float[] out = new float[2];
        // Physical swipe up: rawX increases (400 -> 600), rawY constant -> y' decreases (up)
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1071, 0, 1763, 400f, 800f, out);
        assertArrayEquals(new float[]{800f, 671f}, out, 0.001f);
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1071, 0, 1763, 600f, 800f, out);
        assertArrayEquals(new float[]{800f, 471f}, out, 0.001f);

        // Physical swipe left: rawY decreases (900 -> 700), rawX constant -> x' decreases (left)
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1071, 0, 1763, 500f, 900f, out);
        assertArrayEquals(new float[]{900f, 571f}, out, 0.001f);
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1071, 0, 1763, 500f, 700f, out);
        assertArrayEquals(new float[]{700f, 571f}, out, 0.001f);

        // Physical bottom-right corner (rawX=0, rawY=1763) -> (1763, 1071)
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1071, 0, 1763, 0f, 1763f, out);
        assertArrayEquals(new float[]{1763f, 1071f}, out, 0.001f);
    }

    @Test
    public void leavesLandscapePadCoordinatesUnchanged() {
        float[] out = new float[2];
        PogoTouchpadRotation.mapGrabbedPadContact(0, 1763, 0, 1071, 400f, 800f, out);
        assertArrayEquals(new float[]{400f, 800f}, out, 0.001f);
    }

    @Test
    public void buildsMatchingAffineRotationMatrix() {
        assertArrayEquals(
                new float[]{0f, 1f, 0f, -1f, 0f, 1071f, 0f, 0f, 1f},
                PogoTouchpadRotation.rotationMatrixValues(0f, 1071f),
                0.001f);
    }

    @Test
    public void remapsXYAxesOnlyWhenRotated() {
        assertEquals(MotionEvent.AXIS_Y, PogoTouchpadRotation.remapAxis(true, MotionEvent.AXIS_X));
        assertEquals(MotionEvent.AXIS_X, PogoTouchpadRotation.remapAxis(true, MotionEvent.AXIS_Y));
        assertEquals(MotionEvent.AXIS_X, PogoTouchpadRotation.remapAxis(false, MotionEvent.AXIS_X));
        assertEquals(MotionEvent.AXIS_Y, PogoTouchpadRotation.remapAxis(false, MotionEvent.AXIS_Y));
        assertEquals(MotionEvent.AXIS_PRESSURE, PogoTouchpadRotation.remapAxis(true, MotionEvent.AXIS_PRESSURE));
    }
}
