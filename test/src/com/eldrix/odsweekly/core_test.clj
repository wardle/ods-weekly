(ns com.eldrix.odsweekly.core-test
  (:require [clojure.test :refer [deftest is use-fixtures]]
            [com.eldrix.odsweekly.core :as ow]
            [com.eldrix.odsweekly.live :as live]))

(use-fixtures :once live/with-svc)

(deftest test-gp-by-gmc-number
  (let [gp (live/mapped-gp)]
    (is (= [gp] (ow/gp-by-gmc-number live/*svc* (:gmcReferenceNumber gp))))))

(deftest test-surgery-gps
  (doseq [{:keys [parent organisationCode]} [(live/mapped-gp) (live/unmapped-gp)]
          :let [gps (ow/surgery-gps live/*svc* parent)]]
    (is (= #{[parent "A"]} (set (map (juxt :parent :statusCode) gps))))
    (is (some #(= organisationCode (:organisationCode %)) gps))))
