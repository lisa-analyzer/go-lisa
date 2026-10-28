package it.unive.golisa.hf.util;

import it.unive.golisa.golang.api.signature.FuncGoLangApiSignature;
import it.unive.golisa.golang.api.signature.MethodGoLangApiSignature;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * This class contains useful utility methods and constants for handling
 * Hyperledger Fabric chaincode code members.
 */
public class HFUtils {

	/**
	 * The package name of the {@code shim} module.
	 */
	public static final String SHIM_PACKAGE = "github.com/hyperledger/fabric-chaincode-go/shim";

	private static Set<String> errorReturningShimMembers;

	/**
	 * Yields {@code true} if {@code targetName} is the name of a
	 * {@code shim}/{@code ChaincodeStub} function or method that may return
	 * an {@code error} (e.g., {@code PutState}, {@code SetEvent},
	 * {@code GetCreator}). Reaching such a call without an error means that
	 * the chaincode execution may have proceeded successfully.
	 *
	 * @param targetName the name of the called target
	 *
	 * @return {@code true} if {@code targetName} may return an {@code error}
	 */
	public static boolean mayReturnError(String targetName) {
		if (errorReturningShimMembers == null)
			computeErrorReturningShimMembers();
		return errorReturningShimMembers.contains(targetName);
	}

	private static void computeErrorReturningShimMembers() {
		errorReturningShimMembers = new HashSet<>();

		HFSignatures signatures = new HFSignatures();

		Set<MethodGoLangApiSignature> methods = signatures.getMapMethod().get(SHIM_PACKAGE);
		if (methods != null)
			for (MethodGoLangApiSignature m : methods)
				if (Arrays.asList(m.getRet()).contains("error"))
					errorReturningShimMembers.add(m.getName());

		Set<FuncGoLangApiSignature> functions = signatures.getMapFunc().get(SHIM_PACKAGE);
		if (functions != null)
			for (FuncGoLangApiSignature f : functions)
				if (Arrays.asList(f.getRet()).contains("error"))
					errorReturningShimMembers.add(f.getName());
	}

}
