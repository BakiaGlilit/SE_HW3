package il.ac.tau.cs.software1.riddle.c;

/**
 * Do not change this code!
 */
public class B {

	public static void main(String[] args) {
		int j = 0;
		j += A.getFirst();
		j += A.getSecond();
		j += A.getThird();
		A a = new A(3);
		j += a.getForth();
		if (j >= 4) {
			System.out.println(j);
			System.out.println("success!");
		}
	}
}
