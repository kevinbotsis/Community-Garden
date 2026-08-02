package com.ufund.api.ufundapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// A few helpful custom assertion methods. Most of them aren't just
// boilerplate, they're unused, how fun is that?
public final class AssertHelpers {
    public static <T> void assertContains(Iterable<T> iterable, T contains) {
        for (T item : iterable) {
            if (item.equals(contains)) return; // All good, passed the assert.
        }
        fail("Iterable object does not contain item '" + contains + "'");
    }
    public static <T> void assertContains(T[] array, T contains) {
        // Java is weird asf. Despite the for (var : obj) syntax being supported
        // for an array type, it doesn't implement Iterable<T>??? Now I have to
        // write an exact duplicate of my code because no way, no baby.
        for (T item : array) {
            if (item.equals(contains)) return; // All good, passed the assert.
        }
        fail("Array does not contain item '" + contains + "'");
    }
    
    public static <T> void assertAny(Iterable<T> iterable, IPredicateQuery<T> predicate) {
        for (T item : iterable) {
            if (predicate.isMatch(item)) return; // All good, passed the assert.
        }
        fail("Iterable object does not contain any item that is matched by the predicate.");
    }
    public static <T> void assertAny(T[] array, IPredicateQuery<T> predicate) {
        for (T item : array) {
            if (predicate.isMatch(item)) return; // All good, passed the assert.
        }
        fail("Array does not contain any item that is matched by the predicate.");
    }

    public static void assertEmpty(Iterable<?> iterable) {
        for (Object item : iterable) {
            fail("Iterable was not empty when it should be.");
            return;
        }
    }
    public static void assertEmpty(Object[] array) {
        assertEquals(0, array.length, "Array was not empty when it should be.");
    }
    public static void assertNotEmpty(Iterable<?> iterable) {
        boolean empty = true;
        for (Object item : iterable) {
            empty = false;
            break;
        }
        if (empty) fail("Iterable was empty when it shouldn't have been.");
    }
    public static void assertNotEmpty(Object[] array) {
        assertNotEquals(0, array.length, "Iterable was empty when it shouldn't have been.");
    }

    public static void assertSimilar(long expected, long actual, long tolerance) {
        long diff = expected - actual;
        if (diff > tolerance) assertEquals(expected, actual);
    }

    public static void assertStatusCode(HttpStatus expected, ResponseEntity<?> actual) {
        assertEquals(expected.value(), actual.getStatusCode().value());
    }

    @FunctionalInterface
    public static interface IPredicateQuery<T>
    {
        public boolean isMatch(T item);
    }
}
