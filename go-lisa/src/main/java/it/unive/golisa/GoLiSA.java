package it.unive.golisa;

import static it.unive.lisa.DefaultConfiguration.defaultTypeDomain;
import static it.unive.lisa.DefaultConfiguration.simpleDomain;

import it.unive.golisa.analysis.GoIntervalDomain;
import it.unive.golisa.analysis.entrypoints.EntryPointsFactory;
import it.unive.golisa.analysis.entrypoints.EntryPointsUtils;
import it.unive.golisa.analysis.ni.IntegrityNIDomain;
import it.unive.golisa.analysis.taint.GoThreeLevelsTaint;
import it.unive.golisa.analysis.taint.NonDetTaintDomain;
import it.unive.golisa.analysis.taint.UCCITaintDomain;
import it.unive.golisa.analysis.utils.AnalysisPreRequirementsUtils;
import it.unive.golisa.analysis.utils.FileInfo;
import it.unive.golisa.checker.DivByZeroChecker;
import it.unive.golisa.checker.GoRoutineSourcesChecker;
import it.unive.golisa.checker.IntegrityNIChecker;
import it.unive.golisa.checker.NumericalOverflowOfVariablesChecker;
import it.unive.golisa.checker.TaintChecker;
import it.unive.golisa.checker.UntrustedCrossContractInvocationsChecker;
import it.unive.golisa.checker.hf.CchiUtils;
import it.unive.golisa.checker.hf.CrossChannelInvocationsIssuesChecker;
import it.unive.golisa.checker.hf.CrossChannelInvocationsWriteOpsAndEventEmitChecker;
import it.unive.golisa.checker.hf.UnhandledErrorsChecker;
import it.unive.golisa.checker.hf.cci.CrossContractInvocationInformation;
import it.unive.golisa.checker.hf.events.EmptyEventNameChecker;
import it.unive.golisa.checker.hf.events.EventEmitWithNoSuccessChecker;
import it.unive.golisa.checker.hf.events.MultipleEventEmitChecker;
import it.unive.golisa.checker.hf.readwrite.ReadWritePairChecker;
import it.unive.golisa.checker.hf.readwrite.ReadWritePathChecker;
import it.unive.golisa.frontend.GoFrontEnd;
import it.unive.golisa.interprocedural.RelaxedInformationFlowOpenCallPolicy;
import it.unive.golisa.loader.AnnotationLoader;
import it.unive.golisa.loader.EntryPointLoader;
import it.unive.golisa.loader.annotation.AnnotationSet;
import it.unive.golisa.loader.annotation.CodeAnnotation;
import it.unive.golisa.loader.annotation.FrameworkNonDeterminismAnnotationSetFactory;
import it.unive.golisa.loader.annotation.sets.PhantomReadAnnotationSet;
import it.unive.golisa.loader.annotation.sets.UCCIPhase1AnnotationSet;
import it.unive.lisa.AnalysisSetupException;
import it.unive.lisa.LiSA;
import it.unive.lisa.analysis.heap.pointbased.PointBasedHeap;
import it.unive.lisa.analysis.numeric.Sign;
import it.unive.lisa.analysis.string.tarsis.Tarsis;
import it.unive.lisa.conf.LiSAConfiguration;
import it.unive.lisa.interprocedural.ReturnTopPolicy;
import it.unive.lisa.interprocedural.callgraph.RTACallGraph;
import it.unive.lisa.interprocedural.context.ContextBasedAnalysis;
import it.unive.lisa.outputs.HtmlResults;
import it.unive.lisa.outputs.JSONReportDumper;
import it.unive.lisa.program.Program;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeMemberDescriptor;
import it.unive.lisa.program.cfg.statement.Statement;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Go frontend for LiSA.
 * 
 * @author <a href="mailto:luca.olivieri@unive.it">Luca Olivieri</a> and
 *             <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class GoLiSA {

	private static final Logger LOG = LogManager.getLogger(GoLiSA.class);

	/**
	 * Entry point of {@link GoLiSA}.
	 * 
	 * @param args the arguments
	 * 
	 * @throws AnalysisSetupException if something goes wrong with the analysis
	 */
	public static void main(String[] args) throws AnalysisSetupException {

		Options options = new Options();

		Option input = new Option("i", "input", true, "input file path");
		input.setRequired(false);
		input.setArgName("file");
		options.addOption(input);

		Option contractInfo = new Option("ci", "contractinfo", true,
				"the deployment name and channel of the contract to analyze (Hyperledger Fabric only)");
		contractInfo.setRequired(false);
		options.addOption(contractInfo);
		contractInfo.setArgs(2);
		contractInfo.setArgName("name> <channel");

		Option output = new Option("o", "output", true, "output file path");
		output.setRequired(false);
		output.setArgName("directory");
		options.addOption(output);

		Option framework = new Option("f", "framework", true,
				"framework to analyze (hyperledger-fabric, cosmos-sdk, tendermint-core)");
		framework.setRequired(false);
		framework.setArgName("framework");
		options.addOption(framework);

		Option analysis_opt = new Option("a", "analysis", true, "the analysis to perform (taint, non-interference)");
		analysis_opt.setRequired(false);
		analysis_opt.setArgName("analysis");
		options.addOption(analysis_opt);

		Option crosscontract_opt = new Option("xc", "crosscontract", false,
				"set cross-contract analysis (Hyperledger Fabric only)");
		crosscontract_opt.setRequired(false);
		options.addOption(crosscontract_opt);

		Option dump_opt = new Option("d", "dumpAnalysis", false, "dump the analysis");
		dump_opt.setRequired(false);
		options.addOption(dump_opt);

		Option dumpAdditionalAnalysisInfo = new Option("u", "dumpAdditionalAnalysisInfo", false,
				"dump additional info to improve user experience if allowed by the analysis");
		dumpAdditionalAnalysisInfo.setRequired(false);
		options.addOption(dumpAdditionalAnalysisInfo);
		
		Option nepf_opt = new Option("noEntryPointsFallback", false, "If no entrypoints are detected during analysis, treat all functions as entrypoints");
		nepf_opt.setRequired(false);
		options.addOption(nepf_opt);

		Option helpOption = new Option("h", "help", false, "Print this help message");
		options.addOption(helpOption);

		CommandLineParser parser = new DefaultParser();
		HelpFormatter formatter = new HelpFormatter();
		CommandLine cmd = null;

		try {
			cmd = parser.parse(options, args);

			if (cmd.hasOption("h") || args.length == 0) {
				formatter.printHelp("go-lisa", options, true);
				System.exit(0);
			}
		} catch (ParseException e) {
			System.out.println(e.getMessage());
			formatter.printHelp("help", options);

			System.exit(1);
		}

		List<FileInfo> fileInfos = new ArrayList<>();

		String[] arguments = args;
		String currentInput = null, currentName = null, currentChannel = null;

		for (int i = 0; i < arguments.length; i++) {
			switch (arguments[i]) {
			case "-i":
			case "--input":
				if (currentInput != null && currentName != null && currentChannel != null) {
					fileInfos.add(new FileInfo(currentInput, currentName, currentChannel));
				}
				currentInput = arguments[++i];
				currentName = null;
				currentChannel = null;
				break;
			case "-ci":
			case "--contractinfo":
				currentName = arguments[++i];
				currentChannel = arguments[++i];
				break;
			}
		}

		// Add the last set of arguments if complete
		if (currentInput != null) {
			fileInfos.add(new FileInfo(currentInput, currentName, currentChannel));
		}

		String outputDir = cmd.getOptionValue("output");

		String analysis = cmd.getOptionValue("analysis");

		boolean crossContractAnalysis = cmd.hasOption(crosscontract_opt);

		for (FileInfo fInfo : fileInfos) {

			LiSAConfiguration conf = new LiSAConfiguration();
			conf.workdir = outputDir + File.separatorChar + "Result" + fileInfos.hashCode();
			conf.outputs.add(new JSONReportDumper());

			if (cmd.hasOption(dump_opt))
				conf.outputs.add(new HtmlResults<>(true));

			AnnotationSet[] annotationSet = new AnnotationSet[] {};
			boolean require2Phase = false;

			ReadWritePairChecker<?, ?> readwritePhase1 = null;
			CrossChannelInvocationsIssuesChecker<?, ?> cchiChecker = null;
			UntrustedCrossContractInvocationsChecker<?, ?, ?> ucciChecker = null;

			File dirPhase1 = null;

			switch (analysis) {

			case "non-determinism":
				annotationSet = FrameworkNonDeterminismAnnotationSetFactory
						.getAnnotationSets(cmd.getOptionValue("framework"));
				conf.syntacticChecks.add(new GoRoutineSourcesChecker());
				conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new NonDetTaintDomain(), defaultTypeDomain());
				conf.semanticChecks.add(new TaintChecker<>("Possible issue of non-determinism."));
				break;
			case "non-determinism-ni":
				annotationSet = FrameworkNonDeterminismAnnotationSetFactory
						.getAnnotationSets(cmd.getOptionValue("framework"));
				conf.syntacticChecks.add(new GoRoutineSourcesChecker());
				conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new IntegrityNIDomain(), defaultTypeDomain());
				conf.semanticChecks.add(new IntegrityNIChecker<>());
				break;
			case "phantom-read":
				annotationSet = new AnnotationSet[] { new PhantomReadAnnotationSet() };
				conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new GoThreeLevelsTaint(), defaultTypeDomain());
				conf.semanticChecks.add(new TaintChecker<>("Possible phantom read."));
				break;
			case "ucci":
				require2Phase = true;

				annotationSet = new AnnotationSet[] { new UCCIPhase1AnnotationSet() };
				conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new GoThreeLevelsTaint(), defaultTypeDomain());
				ucciChecker = new UntrustedCrossContractInvocationsChecker<>();
				conf.semanticChecks.add(ucciChecker);
				break;
			case "cchi":
				conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new Tarsis(), defaultTypeDomain());
				cchiChecker = new CrossChannelInvocationsIssuesChecker<>(!crossContractAnalysis, fInfo.getChannel());
				conf.semanticChecks.add(cchiChecker);
				break;
			case "read-write":

				require2Phase = true;

				conf.openCallPolicy = ReturnTopPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new Tarsis(), defaultTypeDomain());
				readwritePhase1 = new ReadWritePairChecker<>();
				conf.semanticChecks.add(readwritePhase1);

				dirPhase1 = new File(outputDir, "Phase1");
				if (!dirPhase1.exists())
					dirPhase1.mkdirs();

				conf.workdir = dirPhase1.getAbsolutePath();
				break;
			case "unhandled-errors":
				conf.openCallPolicy = ReturnTopPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new Sign(), defaultTypeDomain());
				conf.semanticChecks.add(new UnhandledErrorsChecker<>());
				break;
			case "numerical-issues":
				conf.openCallPolicy = ReturnTopPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new GoIntervalDomain(), defaultTypeDomain());
				conf.semanticChecks.add(new NumericalOverflowOfVariablesChecker<>());
				conf.semanticChecks.add(new DivByZeroChecker<>());
				break;
			case "event-issues":
				conf.openCallPolicy = ReturnTopPolicy.INSTANCE;
				conf.analysis = simpleDomain(new PointBasedHeap(), new Tarsis(), defaultTypeDomain());
				conf.semanticChecks.add(new MultipleEventEmitChecker<>(cmd.hasOption(dumpAdditionalAnalysisInfo)));
				conf.semanticChecks.add(new EmptyEventNameChecker<>());
				conf.semanticChecks.add(new EventEmitWithNoSuccessChecker<>());
				break;
			default:
				System.err.println("Invalid analysis option: " + analysis);
				return;
			}

			File theDir = new File(outputDir);
			if (!theDir.exists())
				theDir.mkdirs();

			Program program = lisaExecution(fInfo.getInput(), annotationSet, cmd.getOptionValue("framework"), analysis,
					cmd.hasOption(nepf_opt), conf);

			if (crossContractAnalysis && program != null) {
				if (analysis.equals("cchi")) {
					// program.getAllCFGs().
				}
			}

			File dirPhase2 = new File(outputDir, "Phase2");

			if (require2Phase) {

				conf = new LiSAConfiguration();
				conf.workdir = outputDir;
				conf.outputs.add(new JSONReportDumper());

				if (cmd.hasOption(dump_opt))
					conf.outputs.add(new HtmlResults<>(true));

				dirPhase2 = new File(outputDir, "Phase2");
				if (!dirPhase2.exists())
					dirPhase2.mkdirs();

				conf.workdir = dirPhase2.getAbsolutePath();

				switch (analysis) {
				case "ucci":
					if (ucciChecker.getUCCIs().size() > 0) {
						conf.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
						conf.analysis = simpleDomain(new PointBasedHeap(), new UCCITaintDomain(ucciChecker.getUCCIs()),
								defaultTypeDomain());
						conf.semanticChecks.add(new TaintChecker<>(
								"Possible operation with untrusted information coming from an untrusted cross-contract invocation."));
					}
					break;
				case "read-write":
					conf.openCallPolicy = ReturnTopPolicy.INSTANCE;
					conf.analysis = simpleDomain(new PointBasedHeap(), new Tarsis(), defaultTypeDomain());
					conf.semanticChecks.add(new ReadWritePathChecker<>(readwritePhase1.getReadAfterWriteCandidates(),
							readwritePhase1.getOverWriteCandidates(), cmd.hasOption(dumpAdditionalAnalysisInfo)));
					break;
				default:
					System.err.println("Invalid analysis option requiring phase 2: " + analysis);

				}
				lisaExecution(fInfo.getInput(), annotationSet, cmd.getOptionValue("framework"), analysis, cmd.hasOption(nepf_opt), conf);
			}

			if (crossContractAnalysis) {
				switch (analysis) {

				case "cchi":
					Map<Statement, CrossContractInvocationInformation> cchis = cchiChecker.getCrossChannelInvocations();

					for (FileInfo fi : fileInfos) {
						Set<Statement> cchisToCheck;

						LiSAConfiguration cchis2 = new LiSAConfiguration();
						cchis2.workdir = conf.workdir + File.separatorChar + "xcontract" + File.separatorChar + "Result"
								+ fileInfos.hashCode();
						cchis2.outputs.add(new JSONReportDumper());

						if (cmd.hasOption(dump_opt))
							cchis2.outputs.add(new HtmlResults<>(true));

						cchis2.openCallPolicy = RelaxedInformationFlowOpenCallPolicy.INSTANCE;
						cchis2.analysis = simpleDomain(new PointBasedHeap(), new Tarsis(), defaultTypeDomain());

						cchisToCheck = CchiUtils.computeCchisToCheck(fi, cchis);

						if (cchisToCheck != null && !cchisToCheck.isEmpty()) {
							cchis2.semanticChecks
									.add(new CrossChannelInvocationsWriteOpsAndEventEmitChecker<>(cchisToCheck,
											cmd.hasOption(dumpAdditionalAnalysisInfo)));
							lisaExecution(fi.getInput(), annotationSet, cmd.getOptionValue("framework"), "cchi-write",
									cmd.hasOption(nepf_opt), cchis2);
						}
					}

				default:
					System.err.println("Invalid analysis option requiring cross-contract analysis: " + analysis);
				}
			}
		}

	}

	private static Program lisaExecution(String filePath, AnnotationSet[] annotationSet, String framework,
        String analysis, boolean noEntryPointsFallback, LiSAConfiguration conf) {

    Program program;

    try {
        program = GoFrontEnd.processFile(filePath);

        // Load annotations
        AnnotationLoader annotationLoader = new AnnotationLoader();
        annotationLoader.addAnnotationSet(annotationSet);
        annotationLoader.load(program);

        // Load framework-specific entry points
        EntryPointLoader entryLoader = new EntryPointLoader();
        entryLoader.addEntryPoints(EntryPointsFactory.getEntryPoints(framework));
        entryLoader.load(program);

        // Infer entry points from annotations if none were found
        if (!entryLoader.isEntryFound()) {
            Set<Pair<CodeAnnotation, CodeMemberDescriptor>> appliedAnnotations =
                    annotationLoader.getAppliedAnnotations();

            Set<CFG> inferredEntryPoints =
                    EntryPointsUtils.computeEntryPointSetFromPossibleEntryPointsForAnalysis(
                            program, appliedAnnotations, annotationSet);

            inferredEntryPoints.forEach(program::addEntryPoint);
        }

        // Some analyses require all CFGs to be analyzed.
        boolean analyzeAllCFGs =
                "numerical-issues".equals(analysis)
                || "div-by-zero".equals(analysis)
                || isContractAPIHyperledgerFabric(program, framework);

        if (analyzeAllCFGs) {
            program.getAllCFGs().forEach(program::addEntryPoint);
        }

        // Optionally fall back to treating all CFGs as entry points.
        if (program.getEntryPoints().isEmpty() && noEntryPointsFallback) {
            program.getAllCFGs().forEach(program::addEntryPoint);
        }

        // Configure interprocedural analysis when entry points are available.
        if (!program.getEntryPoints().isEmpty()) {
            conf.interproceduralAnalysis = new ContextBasedAnalysis<>();
            conf.callGraph = new RTACallGraph();
        } else {
            LOG.info(noEntryPointsFallback
                    ? "No CFG computed!"
                    : "Entry points not found!");
        }

    } catch (ParseCancellationException e) {
        LOG.error("Parsing error in file " + filePath, e);
        return null;
    } catch (IOException e) {
        LOG.error("Unable to read file " + filePath, e);
        return null;
    } catch (UnsupportedOperationException e) {
        LOG.error("Unsupported operation while processing file " + filePath, e);
        return null;
    } catch (Exception e) {
        LOG.error("Unexpected error while processing file " + filePath, e);
        return null;
    }

    // Check analysis prerequisites before running LiSA
    if (!AnalysisPreRequirementsUtils.satisfyPrerequirements(program, analysis)) {
        LOG.info("Prerequisites for analysis '" + analysis + "' are not satisfied.");
        return program;
    }

    LiSA lisa = new LiSA(conf);

    try {
        lisa.run(program);
    } catch (Exception e) {
        LOG.error("Error while running analysis '" + analysis + "'", e);
    }

    return program;
}

	private static boolean isContractAPIHyperledgerFabric(Program program, String framework) {
		boolean isContractAPI = framework.toUpperCase().equals("HYPERLEDGER-FABRIC") && program.getUnits().stream()
				.anyMatch(u -> u.getName().contains("contractapi"));
		return isContractAPI;
	}

}