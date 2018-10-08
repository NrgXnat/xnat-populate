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
| REG                                                                         | TCIA_REG (TCIA API key required)                                                  |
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


| I'm looking for some data with the SOP Class UID...                         | SOP Class                                                                         | Find it in projects...                                 | Example session...                                                  |
|-----------------------------------------------------------------------------|-----------------------------------------------------------------------------------|--------------------------------------------------------|---------------------------------------------------------------------|
| 1.2.840.10008.5.1.4.1.1.1                                                   | Computed Radiography Image Storage                                                | chestQ3                                                | chestQ3/arc001/LIDC-IDRI-0004_CR                                    |
| 1.2.840.10008.5.1.4.1.1.1.1                                                 | Digital X-Ray Image Storage - For Presentation                                    | chestQ3                                                | chestQ3/LIDC-IDRI-0002_DX                                           |
| 1.2.840.10008.5.1.4.1.1.1.2                                                 | Digital Mammography X-Ray Image Storage - For Presentation                        | Mammo_MEG                                              | Mammo_MEG/009001_MEG                                                |
| 1.2.840.10008.5.1.4.1.1.2                                                   | CT Image Storage                                                                  | PETCT_X9                                               | PETCT_X9/Jacobs_14-008-M2_PETCT                                     |
| 1.2.840.10008.5.1.4.1.1.3.1                                                 | Ultrasound Multi-frame Image Storage                                              | ALI_US_X8W                                             | ALI_US_X8W/SIDJDD_US2                                               |
| 1.2.840.10008.5.1.4.1.1.4                                                   | MR Image Storage                                                                  | BMN_Pilot                                              | BMN_Pilot/UCSF-BR-01_v00                                            |
| 1.2.840.10008.5.1.4.1.1.4.1                                                 | Enhanced MR Image Storage                                                         | Fruit_Struct                                           | Fruit_Struct/Dragon_Fruit_MR1                                       |
| 1.2.840.10008.5.1.4.1.1.4.2                                                 | MR Spectroscopy Storage                                                           | Rad_Review                                             | Rad_Review/7-OV-44B-Z_M_00001                                       |
| 1.2.840.10008.5.1.4.1.1.6                                                   | Ultrasound Image Storage (Retired)                                                | TS_Set                                                 | 1_2_840_10008_1_2_1                                                 |
| 1.2.840.10008.5.1.4.1.1.6.1                                                 | Ultrasound Image Storage                                                          | ALI_US_X8W                                             | ALI_US_X8W/SIDJDD_US2                                               |
| 1.2.840.10008.5.1.4.1.1.7                                                   | Secondary Capture Image Storage                                                   | Mammo_MEG                                              | Mammo_MEG/009001_MEG                                                |
| 1.2.840.10008.5.1.4.1.1.11.1                                                | Grayscale Softcopy Presentation State Storage                                     | Knee_Pilot                                             | Knee_Pilot/Ingenia-436                                              |
| 1.2.840.10008.5.1.4.1.1.12.1                                                | X-Ray Angiographic Image Storage                                                  | Angio_XA                                               | Angio_XA/556342B                                                    |
| 1.2.840.10008.5.1.4.1.1.20                                                  | Nuclear Medicine Image Storage                                                    | Card_001                                               | Card_001/NM_Card_NM1                                                |
| 1.2.840.10008.5.1.4.1.1.66                                                  | Raw Data Storage                                                                  | Fruit_Struct                                           | Fruit_Struct/Dragon_Fruit_MR1                                       |
| 1.2.840.10008.5.1.4.1.1.66.3                                                | Deformable Spatial Registration Storage                                           | TCIA_REG                                               | TCIA_REG/HN-CHUM-002_43knhuz1smrklompp68ff5tz1                      |
| 1.2.840.10008.5.1.4.1.1.66.4                                                | Segmentation Storage                                                              | SEG_DEMO                                               | SEG_DEMO/QIN-HEADNECK-01-0028                                       |
| 1.2.840.10008.5.1.4.1.1.67                                                  | Real World Value Mapping Storage                                                  | SEG_DEMO                                               | SEG_DEMO/QIN-HEADNECK-01-0028                                       |
| 1.2.840.10008.5.1.4.1.1.77.1.5.1                                            | Ophthalmic Photography 8 Bit Image Storage                                        | SPEC_OP_OPT                                            | SPEC_OP_OPT/SP3                                                     |
| 1.2.840.10008.5.1.4.1.1.77.1.5.4                                            | Ophthalmic Tomography Image Storage                                               | SPEC_OP_OPT                                            | SPEC_OP_OPT/SP3                                                     |
| 1.2.840.10008.5.1.4.1.1.88.33                                               | Comprehensive SR Storage                                                          | Hosp_PACS                                              | Hosp_PACS/patient_00x8_US                                           |
| 1.2.840.10008.5.1.4.1.1.88.59                                               | Key Object Selection Document Storage                                             | QIN_Breast_DCE-MRI (TCIA API key required)             | QIN_Breast_DCE-MRI/QIN-Breast-DCE-MRI-BC12_vlpv4hjicr94m6vmcg2imt3v |
| 1.2.840.10008.5.1.4.1.1.104.1                                               | Encapsulated PDF Storage                                                          | Hosp_PACS                                              | Hosp_PACS/patient_00x8_US                                           |
| 1.2.840.10008.5.1.4.1.1.128                                                 | Positron Emission Tomography Image Storage                                        | PETCT_X9                                               | PETCT_X9/Jacobs_14-008-M2_PETCT                                     |
| 1.2.840.10008.5.1.4.1.1.481.1                                               | RT Image Storage                                                                  | Text_Detect                                            | Text_Detect/Patient_35                                              |
| 1.2.840.10008.5.1.4.1.1.481.2                                               | RT Dose Storage                                                                   | TCIA_RT (TCIA API key required)                        | TCIA_RT/STS_014_1hhnsg68xn3mewbwdobqso8jd                           |
| 1.2.840.10008.5.1.4.1.1.481.3                                               | RT Structure Set Storage                                                          | TCIA_RT (TCIA API key required)                        | TCIA_RT/STS_014_1hhnsg68xn3mewbwdobqso8jd                           |
| 1.2.840.10008.5.1.4.1.1.481.5                                               | RT Plan Storage                                                                   | TCIA_RT (TCIA API key required)                        | TCIA_RT/STS_014_1hhnsg68xn3mewbwdobqso8jd                           |
| 1.3.46.670589.11.0.0.12.2                                                   | Philips MR Series Data Storage (Private)                                          | Knee_Pilot                                             | Knee_Pilot/Ingenia-436                                              |
| 1.3.46.670589.11.0.0.12.4                                                   | Philips MR ExamCard Storage (Private)                                             | Knee_Pilot                                             | Knee_Pilot/Ingenia-436                                              |

The following plugins are prerequisites for some projects. Usually, the source code is available online, or the compiled plugin can be downloaded from the [XNAT maven server](https://nrgxnat.jfrog.io/nrgxnat).

| Plugin                     | Dependent Projects                                    | Source Code                                                          | Maven Group and Artifact ID                                                                     |
|----------------------------|-------------------------------------------------------|----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| XNAT Container Service     | EventDemo, Nifti_Doc                                  | https://github.com/NrgXnat/container-service                         | org.nrg:containers                                                                              |
| FreeSurfer Common          | FS_Prot_IRBM1, MultiProcArc                           | https://bitbucket.org/nrg_customizations/nrg_plugin_freesurfercommon | org.nrg.xnat.plugin:freesurfer-common                                                           |
| XNAT Radiology Read        | Rad_Review                                            | https://bitbucket.org/nrg_customizations/nrg_plugin_radread          | org.nrg.xnat.plugin:rad-read                                                                    |
| XNAT WMH                   | MultiProcArc, WhiteMatter_P8                          | https://bitbucket.org/nrg_customizations/nrg_plugin_wmh              | org.nrg.xnat.plugin:wmh                                                                         |
