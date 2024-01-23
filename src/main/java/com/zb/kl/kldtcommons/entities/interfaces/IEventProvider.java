//package com.zb.kl.kldtcommons.entities.interfaces;
//
//import com.demo.iot.metadata.EventDefinition;
//import com.demo.iot.metadata.collections.EventDefinitionCollection;
//import com.demo.iot.types.IBaseObject;
//import com.demo.iot.types.collections.KVCollection;
//import org.joda.time.DateTime;
//
//public interface IEventProvider extends IBaseObject {
//  void sendEvent(EventDefinition eventDefinition, DateTime dateTime, KVCollection KVCollection) throws Exception;
//  void sendEvent(String eventName, KVCollection eventData) throws Exception;
//
//  EventDefinitionCollection getFamilyEventDefinitions();
//  EventDefinition getFamilyEventDefinition(String eventName);
//}
