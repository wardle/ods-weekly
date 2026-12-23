(ns com.eldrix.odsweekly.graph-test
  (:require [clojure.test :refer [deftest is use-fixtures]]
            [com.eldrix.odsweekly.graph :as graph]
            [com.eldrix.odsweekly.live :as live]
            [com.wsscode.pathom3.connect.indexes :as pci]
            [com.wsscode.pathom3.interface.eql :as p.eql]))

(use-fixtures :once live/with-svc)

(defn process [ident query]
  (get (p.eql/process (assoc (pci/register graph/all-resolvers) ::graph/svc live/*svc*) [{ident query}])
       ident))

(deftest test-gp-by-gmc-number
  (let [{:keys [organisationCode gmcReferenceNumber givenName surname parent]} (live/mapped-gp)]
    (is (= {:org.hl7.fhir.Practitioner/role
            [{:uk.org.hl7.fhir.Id/gmp-number              organisationCode
              :org.hl7.fhir.Practitioner/name             {:org.hl7.fhir.HumanName/prefix ["Dr"]
                                                           :org.hl7.fhir.HumanName/given  [givenName]
                                                           :org.hl7.fhir.HumanName/family surname}
              :org.hl7.fhir.PractitionerRole/organization {:uk.nhs.fhir.Id/ods-organization parent}}]}
           (process [:uk.org.hl7.fhir.Id/gmc-number gmcReferenceNumber]
                    [:org.hl7.fhir.Practitioner/role])))))

(deftest test-surgery-gps
  (let [{:keys [organisationCode gmcReferenceNumber parent]} (live/mapped-gp)
        gps (:uk.nhs.ord/generalPractitioners
              (process [:uk.nhs.ord/orgId {:uk.nhs.ord.orgId/extension parent}]
                       [:uk.nhs.ord/generalPractitioners]))
        gp (first (filter #(= organisationCode (:uk.org.hl7.fhir.Id/gmp-number %)) gps))]
    (is (= gmcReferenceNumber (:uk.org.hl7.fhir.Id/gmc-number gp)))
    (is (= [organisationCode gmcReferenceNumber]
           (map :org.hl7.fhir.Identifier/value (:org.hl7.fhir.Practitioner/identifier gp))))))
