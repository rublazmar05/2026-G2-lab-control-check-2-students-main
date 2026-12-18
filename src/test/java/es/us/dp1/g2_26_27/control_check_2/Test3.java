package es.us.dp1.g2_26_27.control_check_2;

import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDateTime;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.us.dp1.g2_26_27.control_check_2.booking.pricing.EagerBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.EarlyBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.LenientBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.OvernightBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.SaturdayBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.BookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.InvalidBookingException;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.StandardBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.StrictBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.TruncatingBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.booking.pricing.WeekdayBookingPriceCalculator;
import es.us.dp1.g2_26_27.control_check_2.pricing.BookingPriceCalculatorTest;


public class Test3 extends ReflexiveTest{
    public class WrapperAlgorithm implements BookingPriceCalculator {
        private BookingPriceCalculator algorithm;
        private int numRuns;

        public WrapperAlgorithm(BookingPriceCalculator algorithm) {
            this.algorithm = algorithm;
            this.numRuns = 0;
        }

        public int getNumRuns() {
            return numRuns;
        }

        @Override
        public double price(double hourlyRate, LocalDateTime start, LocalDateTime end) throws InvalidBookingException {
                    numRuns++;
                    return algorithm.price(hourlyRate, start, end);
        }
    }



    @ParameterizedTest
    @MethodSource("provideAlgorithmsAndExpectedResults")
    public void test3BookingPriceCalculatorTests(BookingPriceCalculator alg, boolean shouldFail){
        // A faulty implementation only counts as detected if the same tests pass with a
        // correct one: tests that always fail would otherwise "detect" every fault.
        if (shouldFail) {
            BookingPriceCalculatorTest check = new BookingPriceCalculatorTest();
            check.setCalculator(new StandardBookingPriceCalculator());
            executeTests(check, false);
        }
        // Configure SUT:
        BookingPriceCalculatorTest cdaTest=new BookingPriceCalculatorTest();
        WrapperAlgorithm wrapper = new WrapperAlgorithm(alg);
        cdaTest.setCalculator(wrapper);
        int numberOfExecutedTestMethods=0;
        // ExecuteTests
        numberOfExecutedTestMethods=executeTests(cdaTest, shouldFail);
        if(numberOfExecutedTestMethods<1)
            fail("You have not specified any test method!");
        if(wrapper.getNumRuns() < 1)
            fail("The SUT has not been executed in the test!");
    }

    private void executeAfterEach(BookingPriceCalculatorTest cdaTest) {
        Method[] methods=cdaTest.getClass().getDeclaredMethods();
        for(Method method:methods){
            if(isMethodAnnotatedWithAfterEach(method)){
                try {
                    method.invoke(cdaTest);
                } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
                    System.out.println("Error while trying to invoke method:"+method.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    private int executeTests(BookingPriceCalculatorTest cdaTest, boolean shouldFail) {
        int executed=0;
        Method[] methods=cdaTest.getClass().getDeclaredMethods();
        boolean failDetected=false;
        String message="No test method detected the faulty implementation of the algorithm";
        for(Method method:methods){
            if(isMethodAnnotatedWithTest(method)){
                try {
                    executed++;
                    executeBeforeEach(cdaTest);
                    method.invoke(cdaTest);
                    executeAfterEach(cdaTest);
                }catch(AssertionError assertionError){
                    failDetected=true;
                    message="The test method named "+method.getName()+" failed (and should not)! AsssertionError: "+assertionError.getMessage();
                } catch(InvocationTargetException e){
                    // As in JUnit, any exception thrown by the test method (a failed
                    // assertion of any kind, including the Java assert keyword, or an
                    // unexpected exception) makes the test method fail
                    Throwable cause=e.getTargetException();
                    failDetected=true;
                    message="The test method named "+method.getName()+" failed (and should not)! "
                                +cause.getClass().getSimpleName()+": "+cause.getMessage();
                }catch (IllegalAccessException | IllegalArgumentException  e) {
                    System.out.println("Error while trying to invoke method:"+method.getName());
                }
            }
        }
        if(failDetected!=shouldFail)
            fail(message);
        return executed;
    }

    private void executeBeforeEach(BookingPriceCalculatorTest cdaTest) {
        Method[] methods=cdaTest.getClass().getDeclaredMethods();
        for(Method method:methods){
            if(isMethodAnnotatedWithBeforeEach(method)){
                try {
                    method.invoke(cdaTest);
                } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
                    System.out.println("Error while trying to invoke method:"+method.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    public static Stream<Arguments> provideAlgorithmsAndExpectedResults(){
        return Stream.of(
            Arguments.of(new StandardBookingPriceCalculator(), false),
            Arguments.of(new TruncatingBookingPriceCalculator(), true),
            Arguments.of(new EagerBookingPriceCalculator(), true),
            Arguments.of(new WeekdayBookingPriceCalculator(), true),
            Arguments.of(new SaturdayBookingPriceCalculator(), true),
            Arguments.of(new StrictBookingPriceCalculator(), true),
            Arguments.of(new EarlyBookingPriceCalculator(), true),
            Arguments.of(new LenientBookingPriceCalculator(), true),
            Arguments.of(new OvernightBookingPriceCalculator(), true)
        );
    }

}
