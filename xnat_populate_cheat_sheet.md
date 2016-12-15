# XNAT Populate Cheat Sheet

This contains a list of all of the projects available by default with XNAT Populate, and their uses. Any data imported from the default XNAT Populate project were obtained from publicly accessible sources on the web unless explicitly marked otherwise. The data is being used for demo/dev purposes to demonstrate the capabilities of XNAT. Nevertheless, if you come across the data and are interested in it, the original source of the data (DICOM only) can be found inserted into the (0008,4000) _Identifying Comments_ tag in the DICOM (various DICOM headers may have been modified to make the data easier to use with XNAT). The data found in this demo server should probably not actually be used; instead, go to the original source of the data. The data available is:

__ALI_US_X8W__: Contains ALI Technologies Scanner data. Reason for inclusion: scanner diversity, modality diversity (US/Ultrasound).

Angio_XA: Contains Xray Angiogram imaging data. Reason for inclusion: modality diversity (XA).

BJC_Pat/BJC_Pat_Res: These two projects contain DICOM that was identical on upload. The difference is that BJC_Pat contains an anonymization script, while BJC_Pat_Res does not. Hence, the BJC_Pat_Res project contains sessions with “PHI” (faked PHI of Charlie, Jenny, and Rick), while the corresponding data can be viewed in BJC_Pat to see how the anonymization script added removed the PHI. Reason for inclusion: anonymization.

BMN_Pilot: Contains data from the TCIA’s Breast-MRI-NACT-Pilot project. Reason for inclusion: data quality, highly realistic data, realistic project description, modality diversity (SEG modality scans under MR session).

Card_001: Contains cardiac imaging data. Reason for inclusion: modality diversity (NM modality).

Cat_Imaging: Contains cat pictures converted into DICOM files. Reason for inclusion: highly synthetic data, I like cats.

chestQ3: Contains chest imaging data with CT, CR, and DX modalities. Reason for inclusion: modality diversity (CT, CR, DX).

Fruit_Struct: Contains imaging data of fruits and vegetables in an MRI scanner. Reason for inclusion: the data is really cool.

Hosp_PACS: Contains ultrasound imaging data that was simulated patient data. Reason for inclusion: clinical data.

IHE_MESA_test: Contains variety of IHE MESA Software test data. Reason for inclusion: modality diversity (US, CT, PT, CR), scanner diversity: Philips, Fuji, Siemens.

Knee_Pilot: Contains knee imaging data. Reason for inclusion: modality diversity (PR scans in MR session).

Mammo_MEG: Contains breast imaging data. Reason for inclusion: modality diversity (MG).

Nifti_Proc: Contains BOGUS imaging data from XNAT Workshop 2012. Any subjects labeled *001 have DicomToNifti run on all their sessions, while subjects labeled *002 do not, so the results of a pipeline, or launching a new one can be demonstrated. So, for example, GSU001_v00_mr would already have Nifti generated, but GSU002_v01_mr would not. Reason for inclusion: pipelines (DicomToNifti).

OT_Arc_001: Contains various “other modality” imaging data. Reason for inclusion: modality diversity (OT), public XNAT project accessibility.

PETCT_x9: Contains various PET-CT imaging data. Reason for inclusion: data quality, modality diversity (PET, CT), moderately large number of files.

SEG_DEMO: Contains segmentation (SEG) modality data to demonstrate XNAT’s recently improved ability to handle this type of data. More specifically:
* UCSF* sessions are MR sessions with SEG scans.
* QIN-HEADNECK* sessions are PET/CT sessions with SEG scans.
* 4482356 is a CT scan with a large number (100+!) of SEG scans.
Reason for inclusion: modality diversity (SEG), SEG demo.

SPEC_OP_OPR: Contains Spectralis test data. Reason for inclusion: modality diversity (OP, OPT).

Text_Detect: Contains RSNA2000 dataset to provide a demo sample for the text detection pipeline. Reason for inclusion: text detection pipeline, modality diversity (RTIMAGE, RTSTRUCT, RTPLAN scans in OT Session).

UXE/UXE_London/UXE_NYC/UXE_Seoul: This is a simulated umbrella project. UXE is the main project (umbrella project), and the data is uploaded into the other projects (the sites) with some labels. The data (subjects, sessions) is then shared into the main project and reassigned labels matching the sites. Reason for inclusion: sharing, umbrella project.
