package com.s8.bohr.io.neodymium.codebase;

import java.nio.charset.StandardCharsets;

import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.types.serialized.NdSerialType;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;

/**
 * 
 * <h1>Codebase</h1>
 * <h2>S8 Model foundation</h2>
 * <p>
 * The S8 Model is base on a <code>GphCodebase</code> which is meant to be used
 * on massive scale. procedure is as follows
 * </p>
 * <ul>
 * <li>Step<b>#1</b>: Code your .jar with all classes annotated by
 * <code>S8Type</code> and <code>S8Field</code> (and <code>S8Getter</code>/
 * <code>S8Setter</code>). Names used in annotations MUST NOT be changed in the
 * future. Note that is a good idea to a prefixnig (suffixing) hash for
 * successive versions.</li>
 * <li>Step<b>#2</b>: (First-time) Compile your code using
 * <code>GphCodebase.compile()</code>.</li>
 * <li>Step<b>#3</b>: Your <code>GphCodebase</code> is now compiled (which means
 * that all names have been translated into codes with much more efficient
 * memory footprint. You must now save this compilation using <code>GphCodebase.compose()</code>.</li>
 * <li>Step<b>#4</b>: (Subsequent uses) When booting, server must generate <code>GphCodebase</code> using <code>GphCodebaseBuilder</code>, then
 * use the <code>GphCodebase.parse()</code> method to retrieve the proper encoding.</li>
 * </ul>
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 *
 */
public class NdCodebase {
	
	
	/**
	 * 
	 * @param classes
	 * @param isVerbose
	 * @return
	 * @throws NdBuildException
	 */
	public static NdCodebase from(Class<?>[] classes, boolean isVerbose) throws NdBuildException {
		NdCodebaseBuilder codebaseBuilder = new NdCodebaseBuilder(isVerbose);
		codebaseBuilder.pushObjectTypes(classes);
		return codebaseBuilder.build();
	}
	
	/**
	 * 
	 * @param classes
	 * @return
	 * @throws NdBuildException
	 */
	public static NdCodebase from(Class<?>... classes) throws NdBuildException {
		return from(classes, false);
	}
	
	public static NdCodebase from_DEBUG(Class<?>... classes) throws NdBuildException {
		return from(classes, true);
	}
	


	
	public final static byte[] OPENING_TAG = "<code:>".getBytes(StandardCharsets.US_ASCII);

	public final static byte[] CLOSING_TAG = "</code>".getBytes(StandardCharsets.US_ASCII);

	
	public long revision;
	
	private boolean isVerbose;


	public final Group<NdSerialType<?>> serials;
	

	public final Group<NdObjectType> objects;
	
	
	/**
	 * Note that types length is not equal to nTypes
	 */
	NdObjectType[] objectTypesByCode;
 	
	
	/**
	 * 
	 */
	int nTypes;
	
	int highestTypeCode = 0;
	

	/**
	 * 
	 * @param typesContext
	 */
	public NdCodebase(boolean isVerbose) {
		super();
		
		this.isVerbose = isVerbose;
		
		serials = new Group<NdSerialType<?>>(isVerbose);
		
		objects = new Group<NdObjectType>(isVerbose);
		
	}

	
	public boolean isVerbose() {
		return isVerbose;
	}
	
	void put(NdObjectType type){
		objects.put(type);
	}

	
	
	/**
	 * (Runtime side)
	 * @param outboundTypeName
	 * @return
	 */
	public NdObjectType getTypeByCode(int code) {
		return objectTypesByCode[code];
	}

	
	
}
