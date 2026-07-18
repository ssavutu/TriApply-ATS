(ns triapply-ats.resume.extract
  (:import [org.apache.tika Tika]))

(def tika
  (delay (Tika.)))
