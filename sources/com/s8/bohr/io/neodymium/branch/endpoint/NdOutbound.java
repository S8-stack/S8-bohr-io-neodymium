package com.s8.bohr.io.neodymium.branch.endpoint;

import java.io.IOException;

import com.s8.bohr.atom.protocol.BOHR_Keywords;
import com.s8.bohr.io.neodymium.branch.NdGraphDelta;
import com.s8.meta.api.bytes.ByteOutflow;

/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class NdOutbound {



	private long typeCode = 0;


	public NdOutbound() {
		super();
	}



	/**
	 * 
	 * @return
	 */
	public long createNewTypeCode() {
		return ++typeCode;
	}



	/**
	 * 
	 * @param outflow
	 * @param deltas
	 * @throws IOException
	 */
	private void composeSequence(ByteOutflow outflow, NdGraphDelta[] deltas) throws IOException {
		outflow.putUInt8(BOHR_Keywords.OPEN_SEQUENCE);
		for(NdGraphDelta delta : deltas){
			delta.serialize(this, outflow);
		}
		outflow.putUInt8(BOHR_Keywords.CLOSE_SEQUENCE);
	}
	
	

	/**
	 * 
	 * @param outflow
	 * @throws IOException
	 */
	public void pushFrame(ByteOutflow outflow, NdGraphDelta[] deltas) throws IOException {
		outflow.putByteArray(BOHR_Keywords.FRAME_HEADER);
		composeSequence(outflow, deltas);
		outflow.putByteArray(BOHR_Keywords.FRAME_FOOTER);
	}

}
