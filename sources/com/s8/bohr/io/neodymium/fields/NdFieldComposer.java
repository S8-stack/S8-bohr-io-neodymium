package com.s8.bohr.io.neodymium.fields;

import java.io.IOException;

import com.s8.bohr.atom.protocol.BOHR_Keywords;
import com.s8.bohr.io.neodymium.branch.endpoint.NdOutbound;
import com.s8.meta.api.bytes.ByteOutflow;


/**
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public abstract class NdFieldComposer {


	private boolean isFieldUndeclared;


	public abstract NdField getField();


	public final int code;



	public NdFieldComposer(int code) {
		super();
		this.code = code;
		this.isFieldUndeclared = true;
	}



	/**
	 * 
	 * @param delta
	 * @param outflow
	 * @throws IOException
	 */
	public abstract void publish(NdFieldDelta delta, NdOutbound outbound, ByteOutflow outflow) throws IOException;


	
	public void declareField(ByteOutflow outflow) throws IOException {
		if(isFieldUndeclared) {

			// advertise transmission
			outflow.putUInt8(BOHR_Keywords.DECLARE_FIELD);

			// send field name
			outflow.putStringUTF8(getField().name);

			// send field flow properties
			publishFlowEncoding(outflow);

			// send code
			outflow.putUInt8(code);

			isFieldUndeclared = false;
		}
	}




	/**
	 * 
	 * @param object
	 * @param outflowCode
	 * @param outflow
	 * @throws IOException
	 */
	public void publishFieldHeader(ByteOutflow outflow) throws IOException {
		
		// advertise transmission
		outflow.putUInt8(BOHR_Keywords.SET_VALUE);

		// send code
		outflow.putUInt8(code);

	}


	/**
	 * 
	 * @param outflow
	 * @throws IOException 
	 */
	public abstract void publishFlowEncoding(ByteOutflow outflow) throws IOException;
	

}
