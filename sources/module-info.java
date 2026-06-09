/**
 * @author pierreconvert
 *
 */

import com.s8.bohr.io.neodymium.S8BohrIoNeodymium;
import com.s8.meta.env.modular.S8ModuleDescriptor;


@S8ModuleDescriptor(def = S8BohrIoNeodymium.class)
module com.s8.bohr.io.neodymium {

	
	
	provides com.s8.meta.api.flow.repository.objects.RepoS8VertexFactory with com.s8.bohr.io.neodymium.object.NdVertexFactory;
	
	
	exports com.s8.bohr.io.neodymium;
	

	/* <neodymium> */

	exports com.s8.bohr.io.neodymium.codebase;
	
	
	exports com.s8.bohr.io.neodymium.branch;
	exports com.s8.bohr.io.neodymium.branch.endpoint;
	exports com.s8.bohr.io.neodymium.branch.operations;
	
	exports com.s8.bohr.io.neodymium.io;
	exports com.s8.bohr.io.neodymium.object;
	exports com.s8.bohr.io.neodymium.handlers;
	exports com.s8.bohr.io.neodymium.properties;
	
	exports com.s8.bohr.io.neodymium.exceptions;

	exports com.s8.bohr.io.neodymium.fields;
	exports com.s8.bohr.io.neodymium.fields.primitives;
	exports com.s8.bohr.io.neodymium.fields.arrays;
	exports com.s8.bohr.io.neodymium.fields.objects;
	exports com.s8.bohr.io.neodymium.fields.collections;
	
	exports com.s8.bohr.io.neodymium.repository;
	

	exports com.s8.bohr.io.neodymium.types;
	exports com.s8.bohr.io.neodymium.types.serialized;
	exports com.s8.bohr.io.neodymium.types.structured;
	
	
	exports com.s8.core.bohr.neodymium.demos.repo0;
	exports com.s8.core.bohr.neodymium.demos.repo2;
	exports com.s8.core.bohr.neodymium.demos.repo3;
	
	
	
	
	/* </neodymium> */

	requires transitive com.s8.meta.api;
	requires transitive com.s8.meta.env;
	
	requires transitive com.s8.base.io.bytes;
	requires transitive com.s8.base.io.json;
	
	requires transitive com.s8.bohr.atom;
}