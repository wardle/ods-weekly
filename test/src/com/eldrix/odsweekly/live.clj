(ns com.eldrix.odsweekly.live
  "An index of the latest release, downloaded once per test run. Needs a TRUD API
  key in api-key.txt. Tests choose their records from it, so that no
  practitioner's details are kept in this repository."
  (:require [com.eldrix.odsweekly.core :as ow]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs])
  (:import (java.io File)))

(def ^:private index
  (delay
    (let [f (doto (File/createTempFile "ods-weekly" ".db") (.delete) (.deleteOnExit))]
      (ow/download {:api-key "api-key.txt" :db (str f)})
      f)))

(def ^:dynamic *svc* nil)

(defn with-svc [f]
  (with-open [svc (ow/open-index @index)]
    (binding [*svc* svc]
      (f))))

(defn- select-one [sql]
  (jdbc/execute-one! (str "jdbc:sqlite:" @index) [sql] {:builder-fn rs/as-unqualified-maps}))

(defn mapped-gp
  "An active GP with a GMC mapping."
  []
  (select-one "select * from egpcur, egmcmem where gncPrescriberId=organisationCode and statusCode='A' and parent<>''"))

(defn unmapped-gp
  "An active GP without a GMC mapping."
  []
  (select-one "select * from egpcur where statusCode='A' and parent<>''
               and organisationCode not in (select gncPrescriberId from egmcmem)"))
