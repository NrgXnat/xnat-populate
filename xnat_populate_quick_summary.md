# XNAT Populate Quick Summary

If you are new to XNAT Populate, or want more detailed descriptions, you should read the [Cheat Sheet](xnat_populate_cheat_sheet.md). If you're an XNAT developer looking to see at a glance if a particular configuration (or type of data) is available out-of-the-box, see the table below:

| Looking for...                         | Find it in...                                                                     |
|----------------------------------------|-----------------------------------------------------------------------------------|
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
