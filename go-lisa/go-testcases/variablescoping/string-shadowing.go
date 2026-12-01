package main

// s1 shadows a string variable inside a nested block: the outer binding
// must be restored, unaffected by the inner redeclaration and mutation.
func s1() string {
	s := "outer"
	{
		s := "inner"
		s = s + "-suffix"
	}
	return s
}

// s2 mutates a string variable declared outside the block, without ever
// redeclaring it: the mutation must be visible after the block closes.
func s2() string {
	s := "a"
	{
		s = s + "b"
	}
	s = s + "c"
	return s
}
