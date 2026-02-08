package com.s8.io.bohr.neodymium.tests;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.file.Path;

import com.s8.base.io.bytes.linked.LinkedByteInflow;
import com.s8.base.io.bytes.linked.LinkedByteOutflow;
import com.s8.base.io.bytes.linked.LinkedBytes;
import com.s8.base.io.bytes.linked.LinkedBytesIO;
import com.s8.bohr.io.neodymium.branch.NdBranch;
import com.s8.bohr.io.neodymium.branch.endpoint.NdInbound;
import com.s8.bohr.io.neodymium.branch.endpoint.NdOutbound;
import com.s8.bohr.io.neodymium.codebase.NdCodebase;
import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.meta.api.bytes.ByteInflow;

public class NdBaseTest {
	

	
	
	public final NdCodebase codebase;
	
	public final OutputStreamWriter writer;
	
	public final Path path;
	
	
	public NdBaseTest(Class<?> type) throws NdBuildException {
		super();
		writer = new OutputStreamWriter(System.out);
		path = Path.of("/Users/pc/qx/git/S8-core-db-platinum/output/branch.nd");
		codebase = NdCodebase.from(type);
	}
	
	
	public void writeBranch(NdBranch branch) throws IOException {
		
		
		/* build inflow */
		LinkedByteOutflow outflow = new LinkedByteOutflow();

		/* build outbound session */
		NdOutbound outbound = new NdOutbound(codebase);

		/* push branch */
		outbound.pushFrame(outflow, branch.getSequence());

		/* write to disk */

		LinkedBytesIO.write(outflow.getHead(), path, true);
		
	}

	
	/**
	 * 
	 * @param codebase
	 * @param repoPath
	 * @param id
	 * @param isVerbose
	 * @return
	 * @throws IOException
	 */
	public NdBranch readBranch(String id, boolean isVerbose) throws IOException {

		LinkedBytes head = LinkedBytesIO.read(path, isVerbose);

		/* build inflow */
		ByteInflow inflow = new LinkedByteInflow(head);

		/* build inbound session */
		NdInbound inbound = new NdInbound(codebase);

		/* build branch */
		NdBranch branch = new NdBranch(codebase, id);

		/* load branch */
		inbound.pullFrame(inflow, delta -> branch.appendDelta(delta));

		return branch;
	}
	
	
	
	public void close() throws IOException {
		writer.close();
	}
	
	
	
}
