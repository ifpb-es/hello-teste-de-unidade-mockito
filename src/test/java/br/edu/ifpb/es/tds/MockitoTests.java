package br.edu.ifpb.es.tds;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.doReturn;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

// XXX: Referência: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html
@ExtendWith(MockitoExtension.class)
public class MockitoTests {

	@Mock
	private List<String> mockedList;

	@Mock
	private Mock1 mock;

	@BeforeEach
	void setup(TestInfo testInfo) {
		System.out.println(String.format(">>> Running method: %s...", testInfo.getDisplayName()));
	}

	@AfterEach
	void teardown(TestInfo testInfo) {
		System.out.println(String.format("<<< DONE: %s!", testInfo.getDisplayName()));
	}

	/**
	 * 1. Let's verify some behaviour! (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#1)
	 */
	@Test
	public void cenario01() {
		// mock creation
		List<String> mockedList = mock(List.class);

		// using mock object
		mockedList.add("one");
		mockedList.clear();

		// verification
		verify(mockedList).add("one");
		verify(mockedList).clear();
	}

	/**
	 * 2. How about some stubbing? (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#2)
	 */
	@Test
	public void cenario02() {
		// You can mock concrete classes, not only interfaces
		LinkedList mockedList = mock(LinkedList.class);

		// stubbing
		when(mockedList.get(0)).thenReturn("first");
		when(mockedList.get(1)).thenThrow(new RuntimeException());

		// following prints "first"
		System.out.println(mockedList.get(0));

		// following throws runtime exception XXX
		assertThrows(RuntimeException.class, () -> {
			System.out.println(mockedList.get(1));
		});

		// following prints "null" because get(999) was not stubbed
		System.out.println(mockedList.get(999));

		// Although it is possible to verify a stubbed invocation, usually it's just redundant
		// If your code cares what get(0) returns then something else breaks (often before even verify() gets executed).
		// If your code doesn't care what get(0) returns then it should not be stubbed. Not convinced? See here.
		verify(mockedList).get(0);
	}

	/**
	 * 3. Argument matchers.  (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#3)
	 */
	@Test
	public void cenario03() {
		// mock creation
		List<String> mockedList = mock(List.class);

		// stubbing using built-in anyInt() argument matcher
		when(mockedList.get(anyInt())).thenReturn("element");

		// stubbing using custom matcher (let's say isValid() returns your own matcher implementation):
	 	//when(mockedList.contains(argThat(isValid()))).thenReturn(true);

		// following prints "element"
		System.out.println(mockedList.get(999));

		// you can also verify using an argument matcher
		verify(mockedList).get(anyInt());

		//argument matchers can also be written as Java 8 Lambdas
		mockedList.add("element");
		verify(mockedList).add(argThat(someString -> someString.length() > 5));
	}

	/**
	 * 4. Verifying exact number of invocations / at least x / never (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#4)
	 */
	@Test
	public void cenario04() {
		// mock creation
		List<String> mockedList = mock(List.class);

		// using mock
		mockedList.add("once");

		mockedList.add("twice");
		mockedList.add("twice");

		mockedList.add("three times");
		mockedList.add("three times");
		mockedList.add("three times");

		mockedList.add("five times");
		mockedList.add("five times");
		mockedList.add("five times");
		mockedList.add("five times");
		mockedList.add("five times");

		// following two verifications work exactly the same - times(1) is used by default
		verify(mockedList).add("once");
		verify(mockedList, times(1)).add("once");

		// exact number of invocations verification
		verify(mockedList, times(2)).add("twice");
		verify(mockedList, times(3)).add("three times");

		// verification using never(). never() is an alias to times(0)
		verify(mockedList, never()).add("never happened");

		// verification using atLeast()/atMost()
		verify(mockedList, atMostOnce()).add("once");
		verify(mockedList, atLeastOnce()).add("three times");
		verify(mockedList, atLeast(2)).add("three times");
		verify(mockedList, atMost(5)).add("three times");

	}

	/**
	 * 5. Stubbing void methods with exceptions. (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#5)
	 */
	@Test
	public void cenario05() {
		// mock creation
		List<String> mockedList = mock(List.class);

		doThrow(new RuntimeException()).when(mockedList).clear();

		// following throws RuntimeException:
		assertThrows(RuntimeException.class, () -> {
			mockedList.clear();
		});
	}

	/**
	 * 6. Verification in order. (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#6)
	 */
	@Test
	public void cenario06() {
		// A. Single mock whose methods must be invoked in a particular order
		List<String> singleMock = mock(List.class);

		// using a single mock
		singleMock.add("was added first");
		singleMock.add("was added second");

		// create an inOrder verifier for a single mock
		InOrder inOrder = inOrder(singleMock);

		// following will make sure that add is first called with "was added first, then with "was added second"
		inOrder.verify(singleMock).add("was added first");
		inOrder.verify(singleMock).add("was added second");

		// B. Multiple mocks that must be used in a particular order
		List<String> firstMock = mock(List.class);
		List<String> secondMock = mock(List.class);

		// using mocks
		firstMock.add("was called first");
		secondMock.add("was called second");

		// create inOrder object passing any mocks that need to be verified in order
		inOrder = inOrder(firstMock, secondMock);

		// following will make sure that firstMock was called before secondMock
		inOrder.verify(firstMock).add("was called first");
		inOrder.verify(secondMock).add("was called second");

		// Oh, and A + B can be mixed together at will
	}

	/**
	 * 7. Making sure interaction(s) never happened on mock. (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#7)
	 */
	@Test
	public void cenario07() {
		// mock creation
		List<String> mockOne = mock(List.class);
		List<String> mockTwo = mock(List.class);
		List<String> mockThree = mock(List.class);

		// using mocks - only mockOne is interacted
		mockOne.add("one");

		// ordinary verification
		verify(mockOne).add("one");

		// verify that method was never called on a mock
		verify(mockOne, never()).add("two");

		// verify that other mocks were not interacted
		verifyNoInteractions(mockTwo, mockThree);
	}

	/**
	 * 8. Finding redundant invocations. (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#8)
	 */
	@Test
	public void cenario08() {
		// mock creation
		List<String> mockedList = mock(List.class);

		// using mocks
		mockedList.add("one");
		mockedList.add("two");

		verify(mockedList).add("one");

		// following verification will fail
		//verifyNoMoreInteractions(mockedList);
	}

	/**
	 * 9. Shorthand for mocks creation - @Mock annotation. (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#9)
	 */
	@Test
	public void cenario09() {

		// using mock object
		mockedList.add("one");
		mockedList.clear();

		// verification
		verify(mockedList).add("one");
		verify(mockedList).clear();
	}

	/**
	 * 10. Stubbing consecutive calls (iterator-style stubbing). (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#10)
	 */
	@Test
	public void cenario10() {
		when(mock.someMethod("some arg"))
			.thenThrow(new RuntimeException())
			.thenReturn("foo");

		// when(mock.someMethod("some arg")).thenReturn("one", "two", "three");

		// First call: throws runtime exception:
		try {
			mock.someMethod("some arg");
			fail("Deveria ter lançado exceção na primeira chamada!");
		} catch (RuntimeException re) {
			// OK...
		}

		// Second call: prints "foo"
		assertEquals("foo", mock.someMethod("some arg"));

		// Any consecutive call: prints "foo" as well (last stubbing wins).
		assertEquals("foo", mock.someMethod("some arg"));

		//All mock.someMethod("some arg") calls will return "two"
//		when(mock.someMethod("some arg"))
//				.thenReturn("one")
//		when(mock.someMethod("some arg"))
//				.thenReturn("two")
	}

	/**
	 * 11. Stubbing with callbacks Link icon (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#11)
	 *
	 * <pre>
	 * Allows stubbing with generic Answer interface.
	 *
	 * Yet another controversial feature which was not included in Mockito originally. We recommend simply stubbing with
	 * thenReturn() or thenThrow(), which should be enough to test/test-drive any clean and simple code. However, if you
	 * do have a need to stub with the generic Answer interface, here is an example:
	 * </pre>
	 */
	@Test
	public void cenario11() {

		when(mock.someMethod(anyString())).thenAnswer(new Answer() {

			public Object answer(InvocationOnMock invocation) {
				Object[] args = invocation.getArguments();
				Object method = invocation.getMethod();
				Object mock = invocation.getMock();
				return "called method '" + method + "' with arguments: " + Arrays.toString(args);
			}
		});

		// Following prints "called with arguments: foo"
		System.out.println(mock.someMethod("foo"));
	}

	/**
	 * 12. doReturn()|doThrow()| doAnswer()|doNothing()|doCallRealMethod() family of methods Link icon (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#12)
	 *
	 * <pre>
	 * Stubbing voids requires different approach from when(Object) because the compiler does not like void methods
	 * inside brackets... 
	 * 
	 * doThrow(Throwable) replaces the stubVoid(Object) method for stubbing voids. The main reason is
	 * improved readability and consistency with the family of doAnswer() methods. 
	 * 
	 * Use doThrow() when you want to stub a void method with an exception: 
	 * 1 doThrow(new RuntimeException()).when(mockedList).clear(); 
	 * 2 
	 * 3 //following throws RuntimeException: 
	 * 4 mockedList.clear(); 
	 * 
	 * You can use doThrow(), doAnswer(), doNothing(), doReturn() and
	 * doCallRealMethod() in place of the corresponding call with when(), for any method. It is necessary when you 
	 * 
	 * # stub void methods 
	 * # stub methods on spy objects (see below) 
	 * # stub the same method more than once, to change the behaviour of a mock in the middle of a test. 
	 * 
	 * but you may prefer to use these methods in place of the alternative with
	 * when(), for all of your stubbing calls. Read more about these methods: doReturn(Object) doThrow(Throwable)
	 * doThrow(Class) doAnswer(Answer) doNothing() doCallRealMethod()
	 * </pre>
	 */
	@Test
	public void cenario12() {

		doThrow(new RuntimeException()).when(mockedList).clear();

		//following throws RuntimeException:
		assertThrows(RuntimeException.class, () -> {
			mockedList.clear();
		});
	}

	/**
	 * 13. Spying on real objects Link icon (https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#13)
	 *
	 * <pre>
	 * Spying on real objects.
	 * 
	 * You can create spies of real objects. When you use the spy then the real methods are called (unless a method was stubbed).
	 * 
	 * Real spies should be used carefully and occasionally, for example when dealing with legacy code.
	 * 
	 * Spying on real objects can be associated with "partial mocking" concept. 
	 * Before the release 1.8, Mockito spies were not real partial mocks. 
	 * The reason was we thought partial mock is a code smell. 
	 * At some point we found legitimate use cases for partial mocks 
	 * (3rd party interfaces, interim refactoring of legacy code).
	 * </pre>
	 */
	@Test
	public void cenario13() {

		List list = new LinkedList();
		List spy = spy(list);

		// optionally, you can stub out some methods:
		when(spy.size()).thenReturn(100);

		// using the spy calls *real* methods
		spy.add("one");
		spy.add("two");

		// prints "one" - the first element of a list
		System.out.println(spy.get(0));

		// size() method was stubbed - 100 is printed
		System.out.println(spy.size());

		// optionally, you can verify
		verify(spy).add("one");
		verify(spy).add("two");
		
		// Important gotcha on spying real objects!

		list = new LinkedList();
		spy = spy(list);

		// Impossible: real method is called so spy.get(0) throws IndexOutOfBoundsException (the list is yet empty)
		try {
			when(spy.get(0)).thenReturn("foo");
			fail("Deveria ter sido lançado 'IndexOutOfBoundsException', uma vez que a implementação real é usada.");
		} catch (IndexOutOfBoundsException e) {
			// OK
		}

		// You have to use doReturn() for stubbing
		doReturn("foo").when(spy).get(0);

		assertEquals("foo", spy.get(0));
	}

	// 14. TO BE CONTINUED...

	private static class Mock1 {

		public String someMethod(String param) {
			return "something!";
		}

	}
}
