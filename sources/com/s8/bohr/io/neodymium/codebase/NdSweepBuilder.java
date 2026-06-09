package com.s8.bohr.io.neodymium.codebase;

import java.util.ArrayDeque;
import java.util.Queue;

import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.fields.NdFieldFactory;
import com.s8.bohr.io.neodymium.type.NdObjectTypeBuilder;
import com.s8.meta.api.annotations.S8ObjectType;


/**
 * 
 */
public class NdSweepBuilder {
	
	
	public final static int MAX_DEPTH = 65536;


	
	private final NdCodebase codebase;
	
	private final NdFieldFactory fieldFactory;
	
	private final boolean isVerbose;
	
	


	/**
	 * 
	 */
	private Queue<NdObjectTypeBuilder> queue = new ArrayDeque<NdObjectTypeBuilder>();
	
	

	public NdSweepBuilder(NdCodebase codebase, NdFieldFactory fieldFactory, boolean isVerbose) {
		super();
		this.codebase = codebase;
		this.fieldFactory = fieldFactory;
		this.isVerbose = isVerbose;
		
	}
	
	
	public void start(NdObjectTypeBuilder typeBuilder) {
		queue.add(typeBuilder);
	}


	/**
	 * 
	 * @param type
	 * @throws LithTypeBuildException
	 * @throws LthSerialException 
	 */
	public void pushObjectType(Class<?> type) throws NdBuildException {
	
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
				
				queue.add(new NdObjectTypeBuilder(type, typeAnnotation, isVerbose));
			}
		}
	}

	
	

	/**
	 * 
	 * @return
	 * @throws LthSerialException
	 * @throws LithTypeBuildException
	 * @throws BohrTypeBuildingException
	 */
	public void build() throws NdBuildException {


		int count = 0;
		NdObjectTypeBuilder typeBuilder;
		while(!queue.isEmpty() && count < MAX_DEPTH) {
			typeBuilder = queue.poll();

		
			// check that not already built
			if(!codebase.isTypeKnown(typeBuilder.getRawType())) {
				
				// type
				boolean isBuildable = typeBuilder.process(this);

				// register
				if(isBuildable) { codebase.put(typeBuilder.build()); }
			}

			count++;
		}
		
	}


	public NdFieldFactory getFieldFactory() {
		return fieldFactory;
	}
	
}
