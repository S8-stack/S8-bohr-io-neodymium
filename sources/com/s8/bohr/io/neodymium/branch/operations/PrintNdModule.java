package com.s8.bohr.io.neodymium.branch.operations;

import java.io.IOException;
import java.io.Writer;

import com.s8.bohr.atom.S8ShellStructureException;
import com.s8.bohr.io.neodymium.branch.NdGraph;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.types.structured.NdObjectType;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;

public class PrintNdModule {
	
	/**
	 * 
	 * @throws IOException 
	 */
	public static void print(NdGraph graph, Writer writer) throws IOException {
		
		writer.write("<shell:>\n");
		
		graph.vertices.forEach((_, vertex) -> {
			try {
				NdObjectType type = vertex.type;
				RepoS8Object object = vertex.getObject();
				type.print(object, writer);
			} 
			catch (NdIOException e) {
				e.printStackTrace();
			} 
			catch (IOException e) {
				e.printStackTrace();
			} 
			catch (S8ShellStructureException e) {
				e.printStackTrace();
			}
		});
		writer.write("\n</shell:>");
	}

}
