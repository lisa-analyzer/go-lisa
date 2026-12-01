package main

func m1() {
	v := 1
	{
		v := 2 // v = [2,2]
		v++; // v = [3,3]
	} // v = [1,1]
	
	v--; // v = [0,0]
}

func m2() {
	v := 1
	{
		v++;// v = [2,2]
	}

	v++;// v = [3,3]
}

func m3() {
	v := 1
	{ // v = [1,1]
		v:= 2 // v = [2,2]
		{
			v++; // v = [3,3]
		}
		v++; // v = [4,4]
	}
	v--; // v = [0,0]
}



func m4() {
	v := 5
	{// v = [5,5]
		{
			v := 2 // v = [2,2]
			v++; // v = [3,3]
		}

		v++; // v = [6,6]

		{
			v := 3 // v = [3,3]
			v++; // v = [4,4]
		}
	}
	v--; // v = [5,5]
}

func m5() {
	const n = 0 // cannot be assigned
	{
		n := 1
		{
			n = 5
		}

		n++;
	}
}

// m6 reads and mutates v (declared outside the block) without ever
// redeclaring it inside the block: the value computed inside the block
// must be visible after it closes.
func m6() {
	v := 1
	w := 0
	{
		w = v + 1
		v++
	}
	v++
	_ = w
}

// m7 exercises shadowing inside an if/else statement's blocks: the then
// branch redeclares v (shadowing it), while the else branch mutates the
// outer v directly.
func m7(cond bool) {
	v := 1
	if cond {
		v := 2
		v++
	} else {
		v++
	}
	v++
}


// m8 exercises a variable declared outside a for loop and mutated inside
// its body, without redeclaration.
func m8() {
	v := 1
	for i := 0; i < 3; i++ {
		v++
	}
	v--
}

