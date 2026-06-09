package com.s8.bohr.io.neodymium.codebase;

import java.util.ArrayDeque;
import java.util.Queue;

import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.fields.NdFieldFactory;
import com.s8.bohr.io.neodymium.types.NdTypeBuilder;
import com.s8.bohr.io.neodymium.types.serialized.NdSerialType;
import com.s8.bohr.io.neodymium.types.serialized.NdSerialTypeBuilder;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;
import com.s8.bohr.io.neodymium.types.structured.NdObjectTypeBuilder;
import com.s8.meta.api.annotations.S8ObjectType;
import com.s8.meta.api.annotations.S8SerialType;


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
	private Queue<NdTypeBuilder> queue = new ArrayDeque<>();
	
	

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
	
		Group<NdObjectType> group = codebase.objects;
		
		// must not have already been added
		if(!group.isTypeKnown(type)) {
			
			// retrieve typeAnnotation once and for all
			S8ObjectType typeAnnotation = type.getAnnotation(S8ObjectType.class);

			
			// must be annotated
			if(typeAnnotation != null) {
				
				String serialName = typeAnnotation.name();
				if(group.typesByFrozenName.containsKey(serialName)) {
					throw new NdBuildException("Conflict for serial name: "+serialName+ ", for class : "+type.getName());
				}
				
				queue.add(new NdObjectTypeBuilder(type, typeAnnotation, isVerbose));
			}
		}
	}
	
	
	/**
	 * 
	 * @param type
	 * @throws LithTypeBuildException
	 * @throws LthSerialException 
	 */
	public void pushSerialType(Class<?> type) throws NdBuildException {
	
		Group<NdSerialType<?>> group = codebase.serials;
		
		// must not have already been added
		if(!group.isTypeKnown(type)) {
			
			// retrieve typeAnnotation once and for all
			S8SerialType typeAnnotation = type.getAnnotation(S8SerialType.class);

			
			// must be annotated
			if(typeAnnotation != null) {
				
				String serialName = typeAnnotation.name();
				if(group.typesByFrozenName.containsKey(serialName)) {
					throw new NdBuildException("Conflict for serial name: "+serialName+ ", for class : "+type.getName());
				}
				
				queue.add(new NdSerialTypeBuilder<>(type, typeAnnotation, isVerbose));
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
		NdTypeBuilder typeBuilder;
		while(!queue.isEmpty() && count < MAX_DEPTH) {
			typeBuilder = queue.poll();

		
			// check that not already built
			switch(typeBuilder) {
			
			case NdObjectTypeBuilder objectTypeBuilder : {
				
				if(!codebase.objects.isTypeKnown(objectTypeBuilder.getRawType())) {
					
					// type
					boolean isBuildable = objectTypeBuilder.process(this);

					// register
					if(isBuildable) { codebase.objects.put(objectTypeBuilder.build()); }
				}
				
			} break;
			
			case NdSerialTypeBuilder<?> serialTypeBuilder : {
				if(!codebase.serials.isTypeKnown(serialTypeBuilder.getRawType())) {
					
					// type
					boolean isBuildable = serialTypeBuilder.process(this);

					// register
					if(isBuildable) { codebase.serials.put(serialTypeBuilder.build()); }
				}
				
			} break;
			
			
			default: throw new NdBuildException("Unsupported type : "+typeBuilder);
			
			}
			

			count++;
		}
		
	}


	public NdFieldFactory getFieldFactory() {
		return fieldFactory;
	}
	
}
