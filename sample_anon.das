(0008,0050) ~ ".+" ? (0008,0050) := ""  // Accession Number
(0008,1030) := project                  // Study Description
-(0010,0030)                            // Patient's Birth Date
-(0010,0032)                            // Patient's Birth Time
-(0010,1000)                            // Other Patient IDs
-(0010,1001)                            // Other Patient Names
-(0010,1005)                            // Patient's Birth Name
-(0010,1010)                            // Patient's Age
-(0010,1020)                            // Patient's Size
-(0010,1030)                            // Patient's Weight
-(0010,1040)                            // Patient's Address
-(0010,1060)                            // Patient's Mother's Birth Name
-(0010,2000)                            // Medical Alerts
-(0010,2154)                            // Patient's Telephone Number
-(0010,21B0)                            // Additional Patient History
-(0010,21C0)                            // Pregnancy Status
(0012,0062) := "YES"                    // Patient Identity Removed
(0012,0063) := "XNAT anonymization"     // De-identification Method
-(0018,4000)                            // Acquisition Comments
-(0020,4000)                            // Image Comments
-(0032,4000)                            // Study Comments
-(0038,0300)                            // Current Patient Location
-(0038,4000)                            // Visit Comments
-(0040,1102)                            // Person Address
-(0040,1103)                            // Person Telephone Numbers
-(4000,4000)                            // Text Comments
-(4008,4000)                            // Results Comments
