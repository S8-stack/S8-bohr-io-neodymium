package com.s8.bohr.io.neodymium.codebase;

import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.fields.NdFieldFactory;
import com.s8.bohr.io.neodymium.type.NdObjectTypeBuilder;
import com.s8.meta.api.annotations.S8ObjectType;

/**
 *
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 */
public class NdCodebaseBuilder {
	


	/**
	 * factory
	 */
	private NdFieldFactory fieldFactory;
	

	/**
	 * 
	 */
	private NdCodebase codebase;


	
	private boolean isFinished;
	

	private boolean isVerbose;

	/**
	 * 
	 */
	public NdCodebaseBuilder(boolean isVerbose) {
		super();

		// init context
		codebase = new NdCodebase(isVerbose);
		
		// factory
		fieldFactory = new NdFieldFactory();
		


		this.isVerbose = isVerbose;
		
		//isBuildingInProgress = false;
	}



	/**
	 * 
	 * @return
	 */
	public NdFieldFactory getFieldFactory() {
		return fieldFactory;
	}
	


	public void pushObjectTypes(Class<?>[] types) throws NdBuildException {
		if(isFinished) {
			throw new NdBuildException("codebase construction process is now terminated");
		}
		
		for(Class<?> type : types) {
			pushObjectType(type);
		}
	}
	
	

	/**
	 * 
	 * @param type
	 * @throws LithTypeBuildException
	 * @throws LthSerialException 
	 */
	public void pushObjectType(Class<?> type) throws NdBuildException {
		if(isFinished) {
			throw new NdBuildException("codebase construction process is now terminated");
		}
		
		// must not have already been added
		if(!codebase.isTypeKnown(type)) {
			
			// retrieve typeAnnotation once and for all
			S8ObjectType typeAnnotation = type.getAnnotation(S8ObjectType.class);

			
			// must be annotated
			if(typeAnnotation != null) {
				
				String serialName = typeAnnotation.name();
				if(codebase.objectTypesByFrozenName.containsKey(serialName)) {
					throw new NdBuildException("Conflict for serial name: "+serialName+ ", for class : "+type.getName());
				}
				
				NdSweepBuilder blockBuilder = new NdSweepBuilder(codebase, fieldFactory, isVerbose);
				blockBuilder.start(new NdObjectTypeBuilder(type, typeAnnotation, isVerbose));
				blockBuilder.build();
			}
		}
	}
	

	
	
	
	public NdCodebase build() throws NdBuildException {
		if(isFinished) {
			throw new NdBuildException("codebase construction process is already terminated");
		}
		codebase.nTypes = codebase.objectTypesByRuntimeName.size();
		isFinished = true;
		return codebase;
	}
}
