package com.s8.bohr.io.neodymium.types.serialized;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import com.s8.bohr.io.neodymium.codebase.NdSweepBuilder;
import com.s8.bohr.io.neodymium.exceptions.NdBuildException;
import com.s8.bohr.io.neodymium.types.NdTypeBuilder;
import com.s8.meta.api.annotations.S8ObjectType;
import com.s8.meta.api.annotations.S8Serial;
import com.s8.meta.api.annotations.S8SerialType;
import com.s8.meta.api.exceptions.S8IOException;
import com.s8.meta.api.serial.S8SerialPrototype;
import com.s8.meta.api.serial.S8Serializable;

/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class NdSerialTypeBuilder<T extends S8Serializable> extends NdTypeBuilder {





	private int nVertexReferences;




	private final S8SerialType typeAnnotation;



	private S8SerialPrototype<T> prototype;




	public NdSerialTypeBuilder(Class<?> type, S8SerialType typeAnnotation, boolean isVerbose) {
		super(type, isVerbose);

		this.typeAnnotation = typeAnnotation;
	}







	/**
	 * 
	 * <h1>CALLED SECOND</h1>
	 * @param level
	 * @param factory
	 * @throws BohrTypeBuildingException 
	 * @throws BkException
	 * @throws Exception 
	 */
	public boolean process(NdSweepBuilder sweepBuilder) throws NdBuildException {

		// check status
		check();

		resolveName();

		/* <constructor> */
		retrievePrototype();
		/* </constructor> */

		// recursive extraction
		crawl(baseType, sweepBuilder);
		/* </fields> */

		return isBuildable;
	}





	private void check() {

		int mods = baseType.getModifiers();

		/**
		 * Determine if abstract
		 */


		// is static ?
		if(!Modifier.isAbstract(mods)) {
			if(!baseType.isMemberClass() || (baseType.isMemberClass() && Modifier.isStatic(mods))) {
				if(S8Serializable.class.isAssignableFrom(baseType)) {
					isBuildable = true;
				}
				else if(isVerbose) {
					System.out.println("Type "+baseType+" is not a valid subType for S8Serializable");
				}
			}
			else if(isVerbose) {
				System.out.println("Type "+baseType+" rejected as not static");
			}
		}
		else {
			isBuildable = false;
		}

	}



	/**
	 * <h1>CALLED FIRST</h1>
	 * <p>Reslve name by checking direct case and nested class case.</p>
	 * @throws LithTypeBuildException
	 */
	private void resolveName() throws NdBuildException {
		if(isBuildable) {
			/* <code> */

			if(typeAnnotation==null) {
				throw new NdBuildException("Missing type annotation", baseType);
			}

			Class<?> enclosingType = baseType.getEnclosingClass();
			if(enclosingType!=null) {
				S8ObjectType enclosingTypeAnnotation = enclosingType.getAnnotation(S8ObjectType.class);
				if(enclosingTypeAnnotation!=null) {
					frozenName = typeAnnotation.name()+'@'+enclosingTypeAnnotation.name();
				}
				else {
					frozenName = typeAnnotation.name();
				}
			}
			else {
				frozenName = typeAnnotation.name();
			}
		}

	}



	/**
	 * lookUp this level 
	 * 
	 * @param type
	 * @param factory
	 * @throws LithTypeBuildException
	 * @throws BohrTypeBuildingException 
	 * @throws LthSerialException 
	 */
	public void crawl(Class<?> type, NdSweepBuilder blockBuilder) throws NdBuildException {

		/* <sub-types> */

		/* --> Always to be done, even if not buildable */
		Class<?>[] subTypes = typeAnnotation.sub();
		if(subTypes!=null) {
			for(Class<?> subType : subTypes) {
				blockBuilder.pushSerialType(subType);
			}
		}
		/* </sub-types> */


		/* <nested-types> */

		/* --> Always to be done, even if not buildable */
		Class<?>[] nestedTypes = type.getNestMembers();
		int nNestedTypes = nestedTypes.length;
		for(int i=1; i<nNestedTypes; i++) {
			blockBuilder.pushSerialType(nestedTypes[i]);
		}
		/* </nested-types> */



		// search superclass
		/* --> Always to be done, even if not buildable */
		Class<?> superType = type.getSuperclass();
		if(superType!=null && superType.isAnnotationPresent(S8ObjectType.class)) {

			// append superclass to type to be built and added to the Mapping
			blockBuilder.pushSerialType(superType);

			// perform extract on supertype
			crawl(superType, blockBuilder);
		}


		/* </subTypes> */
	}


	/**
	 * 
	 * @return
	 */
	public Class<?> getRawType() {
		return baseType;
	}



	public void retrievePrototype() throws NdBuildException {
		if(isBuildable) {
			try {

				prototype = getPrototype(baseType);

			} 
			catch (SecurityException e) {
				throw new NdBuildException("missing public constructor with no parameters", baseType);
			}
			catch (ClassCastException e) {
				throw new NdBuildException("Must inherit DkObject", baseType);
			}	
			catch (NoClassDefFoundError e) {
				throw new NdBuildException("Failed to retrieve another class: "+e.getMessage(), baseType);
			}
			catch (S8IOException e) {
				e.printStackTrace();
				throw new NdBuildException("Failed to retrieve another class: "+e.getMessage(), baseType);
			}	
		}
	}



	@SuppressWarnings("unchecked")
	public static <T extends S8Serializable> S8SerialPrototype<T> getPrototype(Class<?> c) throws S8IOException{

		/* <fields> */
		for(Field field : c.getFields()){

			if(field.isAnnotationPresent(S8Serial.class)) {
				int modifiers = field.getModifiers();
				if(!Modifier.isStatic(modifiers)) {
					throw new S8IOException("S8Serial prototype MUST be a static field");
				}

				/*
				if(!Modifier.isFinal(modifiers)) {
					throw new S8IOException("S8Serial prototype MUST be a final field");
				}
				 */

				if(!field.getType().equals(S8SerialPrototype.class)) {
					throw new S8IOException("S8Serial prototype MUST be of type S8Serializable.SerialPrototype");
				}
				try {
					S8SerialPrototype<T> serialPrototype = (S8SerialPrototype<T>) field.get(null);
					if(serialPrototype == null) { throw new S8IOException("Serial protoype field is null for type: " + c.getName()); }
					return serialPrototype;
				} 
				catch (IllegalArgumentException | IllegalAccessException e) {
					throw new S8IOException("Failed to retrieve S8Serial prototype due to: "+e.getMessage());
				}
			}
		}
		/* </fields> */

		/* <methods> */
		for(Method method : c.getMethods()){

			if(method.isAnnotationPresent(S8Serial.class)) {
				int modifiers = method.getModifiers();
				if(!Modifier.isStatic(modifiers)) {
					throw new S8IOException("S8Serial prototype method MUST be a static field");
				}
				if(!method.getReturnType().equals(S8SerialPrototype.class)) {
					throw new S8IOException("S8Serial prototype gen method MUST return an S8SerialPrototype");
				}
				try {
					return (S8SerialPrototype<T>) method.invoke(null, new Object[0]);
				} 
				catch (IllegalArgumentException | IllegalAccessException | InvocationTargetException e) {
					throw new S8IOException("Failed to retrieve S8Serial prototype due to: "+e.getMessage());
				}
			}
		}
		/* </methods> */



		throw new S8IOException("Failed to find the deserializer for class: "+c);
	}



	public void filter(Field field) {
		/*
		// check ownership
		S8Owner ownerAnnotation = field.getAnnotation(S8Owner.class);
		if(ownerAnnotation!=null) {
			// TODO objectType.
		}
		 */
	}






	/**
	 * Post build
	 * @throws NdBuildException 
	 */
	public NdSerialType<T> build() throws NdBuildException {

		if(!isBuildable) {
			throw new NdBuildException("This type is not buildable");
		}

		// generate type
		NdSerialType<T> type = new NdSerialType<>(baseType);


		type.frozenName = frozenName;

		type.prototype = prototype;


		// finalize build
		/*
		fieldBuildersByName.forEach((_, _) -> {
			//builder.build2(this);
		});
		 */

		return type;
	}



	public int onVertexReferenced() {
		return this.nVertexReferences++;
	}


}
