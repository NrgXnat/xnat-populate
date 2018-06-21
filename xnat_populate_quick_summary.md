# XNAT Populate Quick Summary

If you are new to XNAT Populate, or want more detailed descriptions, you should read the [Cheat Sheet](xnat_populate_cheat_sheet.md). If you're an XNAT developer looking to see at a glance if a particular configuration (or type of data) is available out-of-the-box, see the table below:

| Looking for...                         | Find it in...                                                                     |
|----------------------------------------|-----------------------------------------------------------------------------------|
| Reconstructions                        | GBM_Recon                                                                         |
| Non-imaging subject assessors          | Behavior_DB                                                                       |
| Project-level anonymization            | BJC_Pat (has anonymization), BJC_Pat_Res (identical data without anonymization)   |
| Sharing (umbrella project structure)   | UXE, UXE_London, UXE_NYC, UXE_Seoul                                               |
| Sharing (subject pool structure)       | SPP, SPP_MTXV_T, SPP_NS, SPP_QXZ-91_T                                             |
| Session assessors                      | QC_Review (contains Manual QCs), Rad_Review (contains Rad Reads; plugin required) |
| Session assessors w/ data (FreeSurfer) | FS_Prot_IRBM1, MultiProcArc (plugin required)                                     |
| Session assessors w/ data (WMH)        | WhiteMatter_P8, MultiProcArc (plugin required)                                    |
| Containers                             | Nifti_Doc (plugin required)                                                       |
| Event Subscriptions                    | EventDemo (plugin required)                                                       |
| Data from variety of scanners          | ALI_US_X8W, IHE_MESA_test                                                         |
| Data with variety of transfer syntaxes | TS_Set                                                                            |
| Subject & custom scan resources        | ResourceDemo                                                                      |
| Pipeline runs (DicomToNifti)           | Nifti_Proc (requires dcm2nii executable on XNAT's executable PATH)                |
| ECAT7 data (non-DICOM)                 | ecat_Arc                                                                          |
| CR modality DICOM                      | chestQ3, IHE_MESA_test                                                            |
| CT modality DICOM                      | chestQ3, IHE_MESA_test, PETCT_x9, SEG_DEMO                                        |
| DX modality DICOM                      | chestQ3                                                                           |
| MG modality DICOM                      | Mammo_MEG                                                                         |
| NM modality DICOM                      | Card_001                                                                          |
| OP,OPT modality DICOM                  | SPEC_OP_OPT                                                                       |
| PT modality DICOM (PET data)           | IHE_MESA_test, PETCT_X9, SEG_DEMO                                                 |
| RTIMAGE,RTPLAN,RTSTRUCT modality DICOM | Text_Detect                                                                       |
| TCIA RTSTRUCT DICOM (for PET/MR, CT)   | TCIA_RT                                                                           |
| SEG modality DICOM                     | BMN_Pilot, SEG_DEMO                                                               |
| US modality DICOM                      | ALI_US_X8W, IHE_MESA_test                                                         |
| XA modality DICOM                      | Angio_XA                                                                          |
| Custom User Groups                     | MultiProcArc (plugin required)                                                    |
| Custom Variables                       | CV_Demo                                                                           |
| Big data (~50 GB, zipped)              | NIHCC_Chest (plugin required)                                                     |

The following plugins are prerequisites for some projects. Usually, the source code is available online, or the compiled plugin can be downloaded from the [XNAT maven server](https://nrgxnat.jfrog.io/nrgxnat).

| Plugin                     | Dependent Projects                                    | Source Code                                                          | Maven Group and Artifact ID                                                                     |
|----------------------------|-------------------------------------------------------|----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| XNAT Container Service     | EventDemo, Nifti_Doc                                  | https://github.com/NrgXnat/container-service                         | org.nrg:containers                                                                              |
| FreeSurfer Common          | FS_Prot_IRBM1, MultiProcArc                           | https://bitbucket.org/nrg_customizations/nrg_plugin_freesurfercommon | org.nrg.xnat.plugin:freesurfer-common                                                           |
| XNAT Radiology Read        | Rad_Review                                            | https://bitbucket.org/nrg_customizations/nrg_plugin_radread          | org.nrg.xnat.plugin:rad-read                                                                    |
| XNAT WMH                   | MultiProcArc, WhiteMatter_P8                          | https://bitbucket.org/nrg_customizations/nrg_plugin_wmh              | org.nrg.xnat.plugin:wmh                                                                         |
