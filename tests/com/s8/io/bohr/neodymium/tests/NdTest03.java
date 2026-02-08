package com.s8.io.bohr.neodymium.tests;

import java.io.IOException;

import com.s8.bohr.atom.S8ShellStructureException;
import com.s8.bohr.io.neodymium.branch.NdBranch;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.core.bohr.neodymium.demos.repo2.MyBuilding;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;

public class NdTest03 extends NdBaseTest {
	
	/**
	 * 
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception {
		new NdTest03(MyBuilding.class).run();
	}
	
	
	public void run() throws NdBuildException, IOException, S8ShellStructureException {
		
		
		// "com.toto.123.098",
		NdBranch originBranch = new NdBranch(codebase, "master");
		

		MyBuilding building = MyBuilding.create();
		originBranch.commit(new RepoS8Object[] { null, building});
		
		writeBranch(originBranch);
		
		
		NdBranch branch = readBranch("master", false);
		
		// test copy
		NdGraph testCopy = branch.cloneHead();
		originBranch.compareHead(testCopy, writer);
		
		
		close();
	}
	

	public NdTest03(Class<MyBuilding> class1) throws NdBuildException {
		super(class1);
	}
	
	
	
}
