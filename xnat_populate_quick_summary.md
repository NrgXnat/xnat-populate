# XNAT Populate Quick Summary

If you are new to XNAT Populate, or want more detailed descriptions, you should also read the [Cheat Sheet](xnat_populate_cheat_sheet.md). If you're an XNAT developer looking to see at a glance if a particular configuration (or type of data) is available out-of-the-box, see the tables below:

| I'm looking for DICOM data of a particular modality...                      | Find it in...                                                                     |
|-----------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| CR                                                                          | chestQ3, IHE_MESA_test                                                            |
| CT                                                                          | chestQ3, IHE_MESA_test, PETCT_x9, SEG_DEMO                                        |
| DX                                                                          | chestQ3                                                                           |
| KO                                                                          | QIN_Breast_DCE-MRI (TCIA API key required)                                        |
| MG                                                                          | Mammo_MEG                                                                         |
| MR                                                                          | BMN_Pilot (and many more)                                                         |
| NM                                                                          | Card_001                                                                          |
| OP                                                                          | SPEC_OP_OPT                                                                       |
| OPT                                                                         | SPEC_OP_OPT                                                                       |
| PT (PET)                                                                    | IHE_MESA_test, PETCT_X9, SEG_DEMO                                                 |
| RTIMAGE                                                                     | TCIA_RT (TCIA API key required), Text_Detect                                      |
| RTPLAN                                                                      | TCIA_RT (TCIA API key required), Text_Detect                                      |
| RTSTRUCT                                                                    | TCIA_RT (TCIA API key required), Text_Detect                                      |
| RWV                                                                         | QIN-HEADNECK (TCIA API key required)                                              |
| SEG                                                                         | BMN_Pilot, SEG_DEMO                                                               |
| SR                                                                          | QIN-HEADNECK (TCIA API key required)                                              |
| US                                                                          | ALI_US_X8W, IHE_MESA_test                                                         |
| XA                                                                          | Angio_XA                                                                          |


| I'm looking a particular type of XNAT data/concept...                       | Find it in...                                                                     |
|-----------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| Containers                                                                  | Nifti_Doc (plugin required)                                                       |
| Custom User Groups                                                          | MultiProcArc (plugin required)                                                    |
| Custom Variables                                                            | CV_Demo                                                                           |
| Event Subscriptions                                                         | EventDemo (plugin required)                                                       |
| Non-imaging subject assessors                                               | Behavior_DB                                                                       |
| Pipeline runs (DicomToNifti)                                                | Nifti_Proc (requires dcm2nii executable on XNAT's executable PATH)                |
| Project-level anonymization                                                 | BJC_Pat (has anonymization), BJC_Pat_Res (identical data without anonymization)   |
| Reconstructions                                                             | GBM_Recon                                                                         |
| Session assessors                                                           | QC_Review (contains Manual QCs), Rad_Review (contains Rad Reads; plugin required) |
| Session assessors w/ data (FreeSurfer)                                      | FS_Prot_IRBM1, MultiProcArc (plugin required)                                     |
| Session assessors w/ data (WMH)                                             | WhiteMatter_P8, MultiProcArc (plugin required)                                    |
| Sharing (umbrella project structure)                                        | UXE, UXE_London, UXE_NYC, UXE_Seoul                                               |
| Sharing (subject pool structure)                                            | SPP, SPP_MTXV_T, SPP_NS, SPP_QXZ-91_T                                             |
| Subject, session & custom scan resources                                    | ResourceDemo                                                                      |


| I'm looking for something else...                                           | Find it in...                                                                     |
------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| DICOM data from variety of scanners                                         | ALI_US_X8W, IHE_MESA_test                                                         |
| DICOM data encoded in a variety of transfer syntaxes                        | TS_Set                                                                            |
| ECAT7 data (non-DICOM)                                                      | ecat_Arc                                                                          |

The following plugins are prerequisites for some projects. Usually, the source code is available online, or the compiled plugin can be downloaded from the [XNAT maven server](https://nrgxnat.jfrog.io/nrgxnat).

| Plugin                     | Dependent Projects                                    | Source Code                                                          | Maven Group and Artifact ID                                                                     |
|----------------------------|-------------------------------------------------------|----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| XNAT Container Service     | EventDemo, Nifti_Doc                                  | https://github.com/NrgXnat/container-service                         | org.nrg:containers                                                                              |
| FreeSurfer Common          | FS_Prot_IRBM1, MultiProcArc                           | https://bitbucket.org/nrg_customizations/nrg_plugin_freesurfercommon | org.nrg.xnat.plugin:freesurfer-common                                                           |
| XNAT Radiology Read        | Rad_Review                                            | https://bitbucket.org/nrg_customizations/nrg_plugin_radread          | org.nrg.xnat.plugin:rad-read                                                                    |
| XNAT WMH                   | MultiProcArc, WhiteMatter_P8                          | https://bitbucket.org/nrg_customizations/nrg_plugin_wmh              | org.nrg.xnat.plugin:wmh                                                                         |
