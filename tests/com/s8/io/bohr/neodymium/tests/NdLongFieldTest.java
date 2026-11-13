package com.s8.io.bohr.neodymium.tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import com.s8.api.annotations.S8Field;
import com.s8.api.annotations.S8ObjectType;
import com.s8.api.flow.repository.objects.RepoS8Object;
import com.s8.bohr.io.neodymium.branch.NdBranch;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.codebase.NdCodebase;
import com.s8.bohr.io.neodymium.io.NdIOModule;

/**
 * Regression test: a <code>long</code> field written to a branch file must read
 * back with the same value (the scalar long parsers used to read 2 bytes of an
 * 8-byte value, desynchronizing the stream: "Failed to match keyword: 0").
 */
public class NdLongFieldTest {

	@S8ObjectType(name = "long-holder")
	public static class LongHolder extends RepoS8Object {
		public @S8Field(name = "n") int n;
		public @S8Field(name = "epoch") long epoch;
		public @S8Field(name = "stamps") long[] stamps;
		public @S8Field(name = "label") String label;
		public LongHolder() { super(); }
	}

	public static void main(String[] args) throws Exception {
		NdCodebase codebase = NdCodebase.from(LongHolder.class);
		NdIOModule io = new NdIOModule(codebase);
		NdBranch branch = io.createBranch("main");

		LongHolder root = new LongHolder();
		root.n = 7;
		root.epoch = 1763000000123L; // > 2^32: exercises all 8 bytes
		root.stamps = new long[] { -1L, 0L, 1L << 40, Long.MAX_VALUE, Long.MIN_VALUE };
		root.label = "after";

		branch.commit(new RepoS8Object[] { root }, 1L, "x", "c");
		branch.nIO_hasUnsavedChanges = true;

		Path tmp = Files.createTempFile("nd-long-field", ".nd");
		try {
			io.writeBranch(branch, tmp);
			NdGraph graph = io.readBranch(tmp, "main", false).cloneHead();
			LongHolder back = (LongHolder) graph.exposure[0];

			check("n", root.n == back.n, root.n, back.n);
			check("epoch", root.epoch == back.epoch, root.epoch, back.epoch);
			check("stamps", Arrays.equals(root.stamps, back.stamps),
					Arrays.toString(root.stamps), Arrays.toString(back.stamps));
			check("label", root.label.equals(back.label), root.label, back.label);
		}
		finally {
			Files.deleteIfExists(tmp);
		}
		System.out.println("ROUND-TRIP OK");
	}

	private static void check(String name, boolean ok, Object expected, Object actual) {
		if(!ok) { throw new AssertionError(name + ": expected " + expected + " got " + actual); }
		System.out.println(name + " ok: " + actual);
	}
}
