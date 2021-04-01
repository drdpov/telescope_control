package space.ffisherr.telescope;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ExampleUnitTest {

    @Test
    public void test() {
        assertEquals("2500", MainActivity.extractMessage("([2500)([6767)", "["));
        assertEquals("3450", MainActivity.extractMessage("([6767)(]3450)(]6767)", "]"));
        assertEquals("", MainActivity.extractMessage("([6", "]"));
//        assertEquals("", MainActivity.extractMessage("(]6dfvfdtt345t4gg", "]"));
    }

}